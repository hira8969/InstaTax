package ai.instatax.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap

@Composable
actual fun rememberAvatarPickerLauncher(
    onImageSelected: (String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit = remember { {} }

@Composable
actual fun rememberDocumentPickerLauncher(
    onDocumentSelected: (fileName: String, sizeBytes: Long) -> Unit,
    onError: (String) -> Unit,
): () -> Unit = remember { {} }

@Composable
actual fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    // No-op on iOS
}

actual fun decodeAvatarImageBitmap(dataUrl: String): ImageBitmap? = null
