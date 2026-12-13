package ai.instatax.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap

@Composable
actual fun rememberAvatarPickerLauncher(
    onImageSelected: (String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    return remember { {} }
}

actual fun decodeAvatarImageBitmap(dataUrl: String): ImageBitmap? = null
