package com.example.groups

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

@Keep
@IgnoreExtraProperties
data class StudyGroup(
    @DocumentId val id: String = "",
    val inviteCode: String = "",
    val name: String = "",
    val targetClass: String = "AHSEC Board",
    val description: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GroupMessage(
    @DocumentId val id: String = "",
    val groupCode: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

object ShareLinkHelper {
    const val APP_WEB_URL = "https://ais-pre-nm26quxkungs2y2gvxfphc-494444551971.asia-southeast1.run.app"
    private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val random = SecureRandom()

    fun generateInviteCode(length: Int = 8): String {
        val sb = StringBuilder(length)
        repeat(length) {
            sb.append(CODE_ALPHABET[random.nextInt(CODE_ALPHABET.length)])
        }
        return sb.toString()
    }

    fun groupDeepLink(inviteCode: String): String {
        return "topperfocus://join/${inviteCode.trim().uppercase()}"
    }

    fun extractInviteCodeFromLink(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        val fromPath = when {
            trimmed.contains("topperfocus://join/", ignoreCase = true) ->
                trimmed.substringAfter("join/").substringBefore("?").substringBefore("/")
            trimmed.contains("/join/", ignoreCase = true) ->
                trimmed.substringAfter("/join/").substringBefore("?").substringBefore("/")
            else -> trimmed
        }.uppercase()
        return fromPath.takeIf {
            it.length in 6..16 && it.all { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '-' }
        }
    }

    fun buildAppInviteMessage(studentName: String, studentClass: String): String {
        val sender = studentName.trim().ifBlank { "Your friend" }
        return "Study distraction-free with me on EasyPass ($studentClass)! Focus timer, AI tutor, PDF reader & class-only Revision and One-Shot videos.\n\nOpen here: $APP_WEB_URL"
    }

    fun buildGroupInviteMessage(group: StudyGroup, senderName: String): String {
        val sender = senderName.trim().ifBlank { "Your friend" }
        val deepLink = groupDeepLink(group.inviteCode)
        return "$sender invited you to join the study group \"${group.name}\" (${group.targetClass}) on EasyPass!\n\nInvite Code: ${group.inviteCode}\nDirect App Link: $deepLink\nWeb/App Link: $APP_WEB_URL"
    }
}

class StudyGroupsRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to use Study Groups.")
    }

    fun observeMyGroups(userId: String): Flow<List<StudyGroup>> = flow {
        val path = "study_groups"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyGroup::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGroupMessages(groupCode: String, userId: String): Flow<List<GroupMessage>> = flow {
        val path = "study_groups/$groupCode/messages"
        emitAll(
            db.collection("study_groups").document(groupCode).collection("messages")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GroupMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedBy { it.createdAt ?: Timestamp.now() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createGroup(
        name: String,
        targetClass: String,
        description: String,
        displayName: String,
    ): Result<StudyGroup> {
        val cleanName = name.trim()
        val cleanClass = targetClass.trim().ifBlank { "AHSEC Board" }
        val cleanDesc = description.trim().take(200)
        val cleanDisplayName = displayName.trim().take(60).ifBlank { "Topper Student" }

        if (cleanName.length !in 2..60) {
            return Result.failure(IllegalArgumentException("Group name must be between 2 and 60 characters."))
        }

        val code = ShareLinkHelper.generateInviteCode(8)
        val docPath = "study_groups/$code"
        return try {
            val uid = requireUserId()
            val payload = buildMap<String, Any> {
                put("inviteCode", code)
                put("name", cleanName)
                put("targetClass", cleanClass.take(30))
                if (cleanDesc.isNotEmpty()) put("description", cleanDesc)
                put("ownerId", uid)
                put("memberUids", listOf(uid))
                put("memberNames", mapOf(uid to cleanDisplayName))
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("study_groups").document(code).set(payload).await()
            val created = StudyGroup(
                id = code,
                inviteCode = code,
                name = cleanName,
                targetClass = cleanClass.take(30),
                description = cleanDesc,
                ownerId = uid,
                memberUids = listOf(uid),
                memberNames = mapOf(uid to cleanDisplayName),
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun lookupAndJoinGroup(rawCodeOrLink: String, displayName: String): Result<StudyGroup> {
        val code = ShareLinkHelper.extractInviteCodeFromLink(rawCodeOrLink)
            ?: return Result.failure(IllegalArgumentException("Please enter a valid 6–16 character invite code or link."))
        val cleanDisplayName = displayName.trim().take(60).ifBlank { "Topper Student" }
        val docPath = "study_groups/$code"
        return try {
            val uid = requireUserId()
            val ref = db.collection("study_groups").document(code)
            val snap = ref.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("No study group found for code $code."))
            }
            val group = snap.toObject(StudyGroup::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Could not read study group details."))

            if (uid in group.memberUids) {
                return Result.success(group)
            }
            if (group.memberUids.size >= 50) {
                return Result.failure(IllegalStateException("This study group has reached the 50-member limit."))
            }

            val updatedUids = group.memberUids + uid
            val updatedNames = group.memberNames + (uid to cleanDisplayName)
            ref.update(
                mapOf(
                    "memberUids" to updatedUids,
                    "memberNames" to updatedNames,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(group.copy(memberUids = updatedUids, memberNames = updatedNames))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        group: StudyGroup,
        text: String,
        senderName: String,
    ): Result<Unit> {
        val cleanText = text.trim()
        if (cleanText.isEmpty() || cleanText.length > 500) {
            return Result.failure(IllegalArgumentException("Message must be between 1 and 500 characters."))
        }
        val path = "study_groups/${group.inviteCode}/messages"
        return try {
            val uid = requireUserId()
            val cleanSender = senderName.trim().take(60).ifBlank { "Topper Student" }
            val msgRef = db.collection("study_groups")
                .document(group.inviteCode)
                .collection("messages")
                .document()
            val payload = mapOf(
                "groupCode" to group.inviteCode,
                "senderId" to uid,
                "senderName" to cleanSender,
                "text" to cleanText,
                "memberUids" to group.memberUids,
                "createdAt" to FieldValue.serverTimestamp(),
            )
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveGroup(group: StudyGroup): Result<Unit> {
        val docPath = "study_groups/${group.inviteCode}"
        return try {
            val uid = requireUserId()
            if (group.ownerId == uid) {
                return Result.failure(IllegalStateException("As the owner, delete the group instead of leaving."))
            }
            val updatedUids = group.memberUids.filter { it != uid }
            val updatedNames = group.memberNames - uid
            db.collection("study_groups").document(group.inviteCode).update(
                mapOf(
                    "memberUids" to updatedUids,
                    "memberNames" to updatedNames,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGroup(group: StudyGroup): Result<Unit> {
        val docPath = "study_groups/${group.inviteCode}"
        return try {
            requireUserId()
            db.collection("study_groups").document(group.inviteCode).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
