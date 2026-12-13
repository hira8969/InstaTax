package ai.instatax.mobile.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
expect fun rememberAvatarPickerLauncher(
    onImageSelected: (String) -> Unit,
    onError: (String) -> Unit = {},
): () -> Unit

expect fun decodeAvatarImageBitmap(dataUrl: String): ImageBitmap?
