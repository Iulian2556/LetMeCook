package com.example.letmecook.ui.components.newRecipeProposalComponents


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.letmecook.ui.components.editComponents.CustomSlider
import com.example.letmecook.ui.theme.LetMeCookTheme


/*
* Widget that is used to configure an image for the new recipe
*/
@Composable
fun SetImageSection(
    imageUri: String,
    onImageClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp)) // Assicura che l'immagine non esca dai bordi
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onImageClick() },
        contentAlignment = Alignment.Center
    ) {
        if (imageUri.isBlank()) {
            // Stato VUOTO: Mostra l'icona e il testo
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = "Add Image icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "+ Add image",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else {
            // Stato PIENO: Mostra l'immagine usando Coil
            AsyncImage(
                model = imageUri,
                contentDescription = "Recipe Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun PreparationTimeSlider(
    totalMinutes: Int,
    onValueChange: (Int) -> Unit,
    errorMessage: String? = null
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CustomSlider(
                value = totalMinutes.toFloat(),
                onValueChange = { onValueChange(it.toInt()) },
                valueRange = 0f..360f, // Massimo 6 ore
                steps = 23,
                modifier = Modifier.weight(1f)
            )
            // due time box per indicare l'ora e i minuti selezionati tramite lo slider
            TimeBox(value = totalMinutes / 60, label = "h")
            TimeBox(value = totalMinutes % 60, label = "m")
        }

        // Visualizzazione errore se il tempo è 0 ed è stato comunque cliccato post recipe
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun TimeBox(value: Int, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(text = value.toString(), style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            text = label,
            modifier = Modifier.padding(start = 2.dp),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StoringOptionButtonPreview() {
    var isFreezerSelected by remember { mutableStateOf(false) }
    var isFridgeSelected by remember { mutableStateOf(true) }

    LetMeCookTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Seleziona opzioni di conservazione:", style = MaterialTheme.typography.labelLarge)

            Row(modifier = Modifier.fillMaxWidth()) {
                StoringOptionButton(
                    text = "Freezer",
                    isSelected = isFreezerSelected,
                    onClick = { isFreezerSelected = !isFreezerSelected }
                )
                StoringOptionButton(
                    text = "Fridge",
                    isSelected = isFridgeSelected,
                    onClick = { isFridgeSelected = !isFridgeSelected }
                )
            }
        }
    }
}

@Composable
fun StoringOptionButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(4.dp)
            .width(135.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() } // intera box clickable
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onClick() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    checkmarkColor = Color.White
                )
            )

            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}
