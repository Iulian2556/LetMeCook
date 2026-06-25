package com.example.letmecook.ui.components.editComponents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.letmecook.ui.theme.Grey
import com.example.letmecook.ui.theme.LightGrey
import com.example.letmecook.ui.theme.White
import com.example.letmecook.utilities.toTimeLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomRangeSlider(
    title: String,
    currentRange: ClosedFloatingPointRange<Float>,
    valueRange: ClosedFloatingPointRange<Float>,
    onRangeChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    formatLabel: (Float) -> String = { it.toTimeLabel() },
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SliderValueLabel(label = formatLabel(currentRange.start))

            RangeSlider(
                value = currentRange,
                onValueChange = onRangeChange,
                valueRange = valueRange,
                steps = steps,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    activeTrackColor = LightGrey.copy(alpha = 0.5f),
                    inactiveTrackColor = LightGrey.copy(alpha = 0.3f),
                ),
                startThumb = { ThumbCircle() },
                endThumb = { ThumbCircle() },
                track = { rangeSliderState ->
                    SliderDefaults.Track(
                        rangeSliderState = rangeSliderState,
                        modifier = Modifier.height(4.dp),
                        colors = SliderDefaults.colors(
                            activeTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            inactiveTrackColor = LightGrey.copy(alpha = 0.3f)
                        )
                    )
                }
            )

            SliderValueLabel(label = formatLabel(currentRange.endInclusive))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        modifier = modifier,
        thumb = { ThumbCircle() },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                modifier = Modifier.height(4.dp),
                colors = SliderDefaults.colors(
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = LightGrey.copy(alpha = 0.3f)
                )
            )
        }
    )
}

@Composable
fun ThumbCircle() {
    Box(
        modifier = Modifier
            .size(16.dp)
            .shadow(1.dp, CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.8f), CircleShape)
    )
}

@Composable
fun SliderValueLabel(
    label: String,
    modifier: Modifier = Modifier
) {
    val parts = label.split(" ")

    Column(modifier = modifier.padding(horizontal = 4.dp)) {
        for (i in parts.indices step 2) {
            val valueText = parts.getOrNull(i) ?: ""
            val unitText = parts.getOrNull(i + 1) ?: ""

            Row() {
                Surface(
                    modifier = Modifier
                        .height(22.dp)
                        .defaultMinSize(minWidth = 30.dp),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    ),
                    color = White
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = valueText,
                            color = Grey,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                if (unitText.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unitText,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                if (i + 2 < parts.size) {
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
        }
    }
}
