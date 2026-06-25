package com.example.letmecook.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.letmecook.ui.theme.White

@Composable
fun CustomIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    imageVector: ImageVector,
    iconSize: Dp = 30.dp,
    textSize: TextUnit = 16.sp,
    layout: Int = 0, // 0 - vertical, 1 - horizontal
    enabled: Boolean = true,
    showCircle: Boolean = false
) {
    val contentColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)

    @Composable
    fun IconContent() {
        if (showCircle) {
            Box(
                modifier = Modifier
                    .size(iconSize + 12.dp)
                    .clip(CircleShape)
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = imageVector,
                    modifier = Modifier.size(iconSize),
                    contentDescription = text,
                    tint = contentColor
                )
            }
        } else {
            Icon(
                imageVector = imageVector,
                modifier = Modifier.size(iconSize),
                contentDescription = text,
                tint = contentColor
            )
        }
    }

    if (layout == 0) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = onClick,
                enabled = enabled,
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = contentColor,
                    disabledContentColor = contentColor
                )
            ) {
                IconContent()
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = textSize
                ),
                color = contentColor
            )
        }
    } else {
        Row(
            modifier = modifier
                .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            IconContent()
            Spacer(modifier = Modifier.size(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = textSize
                ),
                color = contentColor
            )
        }
    }
}
