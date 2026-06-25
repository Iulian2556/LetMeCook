package com.example.letmecook.ui.components.common

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StickerMessage(
                        stickerImage = "https://firebasestorage.googleapis.com/v0/b/g01-letmecook.firebasestorage.app/o/stickers%2FerrorSticker.png?alt=media&token=fbf3d9f8-7383-45b4-a0a0-4b306abd8b4c",
                        text = state.message,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        is AppState.Success -> {
            content()
        }
    }
}
