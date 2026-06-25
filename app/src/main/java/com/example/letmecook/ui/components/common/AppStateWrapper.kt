package com.example.letmecook.ui.components.common

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.letmecook.data.AppState

@Composable
fun AppStateWrapper(
    state: AppState,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    when (state) {
        is AppState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is AppState.Error -> {
            BackHandler {
                onBack()
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val isLandscape = maxWidth > maxHeight
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    StickerMessage(
                        stickerImage = "https://firebasestorage.googleapis.com/v0/b/g01-letmecook.firebasestorage.app/o/stickers%2FerrorSticker.png?alt=media&token=fbf3d9f8-7383-45b4-a0a0-4b306abd8b4c",
                        text = state.message,
                        modifier = Modifier.fillMaxWidth(),
                        imageSize = if (isLandscape) 150.dp else 270.dp
                    )
                }
            }
        }

        is AppState.Success -> {
            content()
        }
    }
}
