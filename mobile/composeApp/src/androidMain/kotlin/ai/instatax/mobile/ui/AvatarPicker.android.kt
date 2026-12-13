package ai.instatax.mobile.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

@Composable
actual fun rememberAvatarPickerLauncher(
    onImageSelected: (String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val dataUrl = withContext(Dispatchers.IO) {
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { s ->
                        BitmapFactory.decodeStream(s, null, boundsOpts)
                    }

                    var sampleSize = 1
                    val maxDim = max(boundsOpts.outWidth, boundsOpts.outHeight)
                    while (maxDim / sampleSize > 1024) {
                        sampleSize *= 2
                    }

                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    val rawBitmap = context.contentResolver.openInputStream(uri)?.use { s ->
                        BitmapFactory.decodeStream(s, null, decodeOpts)
                    } ?: throw IllegalStateException("Unable to read selected image file.")

                    val minDim = min(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
                    val cropX = (rawBitmap.width - minDim) / 2
                    val cropY = (rawBitmap.height - minDim) / 2
                    val square = Bitmap.createBitmap(rawBitmap, cropX, cropY, minDim, minDim)
                    val scaled = Bitmap.createScaledBitmap(square, 256, 256, true)

                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, 84, out)
                    val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)

                    if (scaled != square) scaled.recycle()
                    if (square != rawBitmap) square.recycle()
                    rawBitmap.recycle()

                    "data:image/jpeg;base64,$b64"
                }
                onImageSelected(dataUrl)
            }.onFailure { err ->
                onError(err.message ?: "Failed to process selected image.")
            }
        }
    }
    return { launcher.launch("image/*") }
}

actual fun decodeAvatarImageBitmap(dataUrl: String): ImageBitmap? {
    val trimmed = dataUrl.trim()
    if (!trimmed.startsWith("data:image/") || !trimmed.contains(";base64,")) return null
    return runCatching {
        val b64Part = trimmed.substringAfter(";base64,")
        val bytes = Base64.decode(b64Part, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}
