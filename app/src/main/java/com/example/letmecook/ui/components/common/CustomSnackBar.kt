package com.example.letmecook.ui.components.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.letmecook.ui.theme.*

@Composable
fun CustomSnackBar(
    modifier: Modifier = Modifier,
    type: Int,
    message: String
) {
    val backgroundColor = when (type) {
        0 -> InfoColor.copy(alpha = 0.7f)  // Info
        1 -> SuccessColor.copy(alpha = 0.7f)  // Success
        2 -> WarningColor.copy(alpha = 0.7f)  // Warning
        3 -> ErrorColor.copy(alpha = 0.7f)     // Error
        else -> Color.Gray.copy(alpha = 0.7f)
    }

    val icon = when (type) {
        0 -> Icons.AutoMirrored.Filled.HelpOutline
        1 -> Icons.Default.CheckCircleOutline
        2 -> Icons.Default.WarningAmber
        3 -> Icons.Default.ErrorOutline
        else -> Icons.Default.Info
    }

    Snackbar(
        modifier = modifier.padding(horizontal = 10.dp, vertical = 20.dp),
        containerColor = backgroundColor,
        shape = RoundedCornerShape(12.dp),

    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
fun CustomSnackbarHost(snackbarData: SnackbarData) {
    val type = snackbarData.visuals.actionLabel?.toIntOrNull() ?: 0
    CustomSnackBar(
        type = type,
        message = snackbarData.visuals.message
    )
}
