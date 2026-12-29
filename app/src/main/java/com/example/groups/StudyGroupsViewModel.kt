package com.example.groups

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface GroupsUiState<out T> {
    data object Loading : GroupsUiState<Nothing>
    data class Success<T>(val data: T) : GroupsUiState<T>
    data class Error(val message: String) : GroupsUiState<Nothing>
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class StudyGroupsViewModel(
    private val repository: StudyGroupsRepository,
    private val currentUserId: String,
) : ViewModel() {

    val groupsState: StateFlow<GroupsUiState<List<StudyGroup>>> =
        repository.observeMyGroups(currentUserId)
            .map<List<StudyGroup>, GroupsUiState<List<StudyGroup>>> { GroupsUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing groups", rootError)
                emit(GroupsUiState.Error(rootError.localizedMessage ?: "Failed to load study groups"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = GroupsUiState.Loading,
            )

    private val _selectedGroup = MutableStateFlow<StudyGroup?>(null)
    val selectedGroup: StateFlow<StudyGroup?> = _selectedGroup.asStateFlow()

    val messagesState: StateFlow<GroupsUiState<List<GroupMessage>>> =
        _selectedGroup
            .flatMapLatest { group ->
                if (group == null) flowOf(GroupsUiState.Success(emptyList()))
                else repository.observeGroupMessages(group.inviteCode, currentUserId)
                    .map<List<GroupMessage>, GroupsUiState<List<GroupMessage>>> { GroupsUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing messages", rootError)
                        emit(GroupsUiState.Error(rootError.localizedMessage ?: "Failed to load messages"))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = GroupsUiState.Success(emptyList()),
            )

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun selectGroup(group: StudyGroup?) {
        _selectedGroup.value = group
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun createGroup(name: String, targetClass: String, description: String, displayName: String) {
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            val res = repository.createGroup(name, targetClass, description, displayName)
            _isBusy.value = false
            res.onSuccess { group ->
                _selectedGroup.value = group
                _statusBanner.value = "Group \"${group.name}\" created! Code: ${group.inviteCode}"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not create group"
            }
        }
    }

    fun joinGroup(rawCodeOrLink: String, displayName: String) {
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            val res = repository.lookupAndJoinGroup(rawCodeOrLink, displayName)
            _isBusy.value = false
            res.onSuccess { group ->
                _selectedGroup.value = group
                _statusBanner.value = "Joined \"${group.name}\"!"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not join group"
            }
        }
    }

    fun sendMessage(group: StudyGroup, text: String, senderName: String) {
        viewModelScope.launch {
            val res = repository.sendMessage(group, text, senderName)
            res.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not send message"
            }
        }
    }

    fun leaveGroup(group: StudyGroup) {
        viewModelScope.launch {
            val res = repository.leaveGroup(group)
            res.onSuccess {
                _selectedGroup.value = null
                _statusBanner.value = "You left \"${group.name}\"."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not leave group"
            }
        }
    }

    fun deleteGroup(group: StudyGroup) {
        viewModelScope.launch {
            val res = repository.deleteGroup(group)
            res.onSuccess {
                _selectedGroup.value = null
                _statusBanner.value = "Deleted \"${group.name}\"."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not delete group"
            }
        }
    }

    private companion object {
        const val TAG = "StudyGroupsVM"
    }
}
