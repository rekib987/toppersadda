package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Copies the user-selected photo from the zero-permission Android Photo Picker into
 * app-private internal storage (downscaled to max 512px JPEG) so it remains valid
 * across restarts without temporary URI permissions expiring.
 */
suspend fun saveProfilePhotoLocally(context: Context, sourceUri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val maxDim = 512
            var sampleSize = 1
            while (
                boundsOpts.outWidth / sampleSize > maxDim * 2 ||
                boundsOpts.outHeight / sampleSize > maxDim * 2
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@runCatching null

            val scaled = scaleBitmapIfNeeded(decoded, maxDim)

            // Clean up any previous avatar files to keep app storage tidy
            context.filesDir.listFiles { file ->
                file.name.startsWith("profile_avatar_") && file.name.endsWith(".jpg")
            }?.forEach { old -> runCatching { old.delete() } }

            val outFile = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            if (scaled !== decoded) {
                decoded.recycle()
            }
            scaled.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= maxDim && height <= maxDim) return bitmap
    val ratio = maxDim.toFloat() / maxOf(width, height).toFloat()
    val newW = (width * ratio).toInt().coerceAtLeast(1)
    val newH = (height * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
}

fun deleteLocalProfilePhoto(path: String) {
    if (path.isBlank()) return
    runCatching {
        val file = File(path)
        if (file.exists()) file.delete()
    }
}

@Composable
fun ProfileAvatar(
    photoPath: String,
    displayName: String,
    size: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.primary,
    borderWidth: Dp = 2.dp,
) {
    val avatarFile = remember(photoPath) {
        photoPath.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    }
    val initials = remember(displayName) {
        displayName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(borderWidth, borderColor, CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (avatarFile != null) {
            AsyncImage(
                model = avatarFile,
                contentDescription = if (displayName.isNotBlank()) {
                    "$displayName profile picture"
                } else {
                    "Profile picture"
                },
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (initials.isNotEmpty()) {
            Text(
                text = initials,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.36f).coerceIn(14f, 34f).sp,
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Default profile avatar",
                tint = Color.White,
                modifier = Modifier.size(size * 0.52f),
            )
        }
    }
}
