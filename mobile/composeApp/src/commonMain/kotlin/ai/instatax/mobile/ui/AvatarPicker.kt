package ai.instatax.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
expect fun rememberAvatarPickerLauncher(
    onImageSelected: (String) -> Unit,
    onError: (String) -> Unit = {},
): () -> Unit

@Composable
expect fun rememberDocumentPickerLauncher(
    onDocumentSelected: (fileName: String, sizeBytes: Long) -> Unit,
    onError: (String) -> Unit = {},
): () -> Unit

@Composable
expect fun PlatformBackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit,
)

expect fun decodeAvatarImageBitmap(dataUrl: String): ImageBitmap?
