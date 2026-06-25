package com.example.letmecook.ui.screens

import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.letmecook.ui.theme.Black
import com.example.letmecook.ui.theme.White

@Composable
fun CameraScreen(
    onStartCamera: (PreviewView) -> Unit,
    onFlipCamera: (PreviewView) -> Unit,
    onTakePhoto: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Black)
    ) {
        val isPortrait = maxHeight > maxWidth

        // Camera Preview
        AndroidView(
            factory = { context ->
                PreviewView(context).also {
                    previewView = it
                    onStartCamera(it)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Back Button Overlay
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 24.dp, start = 24.dp)
                .background(Black.copy(alpha = 0.4f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = White
            )
        }

        val controlBoxModifier = if (isPortrait) {
            Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Black.copy(alpha = 0.2f))
                .padding(bottom = 48.dp, top = 24.dp)
        } else {
            Modifier
                .fillMaxHeight()
                .width(120.dp)
                .align(Alignment.CenterEnd)
                .background(Black.copy(alpha = 0.2f))
                .padding(end = 24.dp, start = 24.dp)
        }

        Box(
            modifier = controlBoxModifier,
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTakePhoto),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = White,
                        style = Stroke(width = 4.dp.toPx())
                    )
                    drawCircle(
                        color = White,
                        radius = size.minDimension / 2f - 6.dp.toPx()
                    )
                }
            }

            val flipButtonModifier = if (isPortrait) {
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 32.dp)
            } else {
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            }

            // Flip Camera Button
            IconButton(
                onClick = { previewView?.let { onFlipCamera(it) } },
                modifier = flipButtonModifier
                    .background(Black.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.FlipCameraAndroid,
                    contentDescription = "Switch Camera",
                    tint = White
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(name = "360x750", widthDp = 360, heightDp = 750, showBackground = true)
@Preview(name = "750x360", widthDp = 750, heightDp = 360, showBackground = true)
@Composable
fun CameraPreview() {
    CameraScreen({}, {}, {}, {})
}
