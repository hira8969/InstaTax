package ai.instatax.mobile.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import kotlin.math.min

@Composable
actual fun rememberAvatarPickerLauncher(onImageSelected: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return@runCatching

            val minDim = min(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
            val cropX = (rawBitmap.width - minDim) / 2
            val cropY = (rawBitmap.height - minDim) / 2
            val square = Bitmap.createBitmap(rawBitmap, cropX, cropY, minDim, minDim)
            val scaled = Bitmap.createScaledBitmap(square, 256, 256, true)

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 84, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (square != rawBitmap) square.recycle()
            if (scaled != square) scaled.recycle()
            rawBitmap.recycle()

            onImageSelected("data:image/jpeg;base64,$b64")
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

