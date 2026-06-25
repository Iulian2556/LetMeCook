package com.example.letmecook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.letmecook.data.user.CookingRole
import com.example.letmecook.ui.components.common.CustomButton
import com.example.letmecook.ui.components.editComponents.LabeledDropDown
import com.example.letmecook.ui.components.editComponents.LabeledTextField
import com.example.letmecook.ui.theme.RedPrimary

@Composable
fun SignupScreen(
    onSignupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "Create your account",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = RedPrimary
            )
        )
        Text(
            text = "Join our community, save your favorite recipes, write your reviews and much other, what are you waiting for?",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(15.dp))

        LabeledTextField(
            label = "Nickname",
            text = "",
            onTextChange = {},
            placeholderText = "P.es. user1999",
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LabeledTextField(
            label = "Name",
            text = "",
            onTextChange = {},
            placeholderText = "P.es. John, Maria",
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LabeledTextField(
            label = "Surname",
            text = "",
            onTextChange = {},
            placeholderText = "P.es. Rossi, Doe",
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LabeledTextField(
            label = "Email",
            text = "",
            onTextChange = {},
            placeholderText = "example@bla.com",
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LabeledDropDown(
            label = "Cooking Role",
            selectedItem = null,
            options = listOf(CookingRole.FOOD_LOVER.displayName, CookingRole.HOME_COOK.displayName, CookingRole.NOVICE.displayName, CookingRole.CHEF.displayName, CookingRole.PROFESSIONAL.displayName),
            itemLabel = { it },
            onItemSelected = {
                // TODO: Handle item selection
            },
            modifier = Modifier.fillMaxWidth()
                .padding(bottom = 10.dp),
        )

        LabeledTextField(
            label = "Password",
            text = "",
            onTextChange = {},
            placeholderText = "Insert your password...",
            trailingIcon = Icons.Default.Visibility,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LabeledTextField(
            label = "Confirm Password",
            text = "",
            onTextChange = {},
            placeholderText = "Confirm your password...",
            trailingIcon = Icons.Default.Visibility,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        CustomButton(
            text = "Create Account",
            onClick = onSignupClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
