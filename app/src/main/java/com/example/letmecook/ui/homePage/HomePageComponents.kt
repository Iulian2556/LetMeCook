package com.example.letmecook.ui.homePage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.letmecook.data.recipe.Recipe
import com.example.letmecook.ui.components.common.EmptyMessage
import com.example.letmecook.ui.profile.ProfilePic
import com.example.letmecook.ui.components.recipeComponents.RecipeCard
import com.example.letmecook.ui.theme.*

@Composable
fun HomeLoggedHeader(
    firstName: String,
    lastName: String,
    profilePicUrl: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfilePic(
            photoUrl = profilePicUrl,
            firstName = firstName,
            lastName = lastName,
            size = 60
        )

        Column(
            modifier = modifier
        ) {
            Text(
                text = "Hi $firstName",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Let's cook something together",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
fun HomeGuestHeader(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        Text(
            "Welcome Guest",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            "Discover recipes from the LetMeCook community",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun FeaturedRecipesSection(
    title: String,
    description: String,
    recipes: List<Recipe>,
    onRecipeClick: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        if(recipes.isEmpty()) {
            EmptyMessage(
                icon = Icons.Default.RestaurantMenu,
                text = "No recommended recipes available yet"
            )
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(
                    items = recipes,
                    key = { recipe -> recipe.id}
                ) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        compact = true,
                        modifier = Modifier.width(230.dp),
                        onClick = { onRecipeClick(recipe) }
                    )
                }
            }
        }
    }
}

@Composable
fun CulturesSection(
    cultures: List<HomeCultureUi>,
    onCultureClick: (HomeCultureUi) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        Text(
            text = "Categories",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Some of the most popular food categories",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (cultures.isEmpty()) {
            EmptyMessage(
                icon = Icons.Default.RestaurantMenu,
                text = "No categories available yet"
            )
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cultures.forEachIndexed { index, culture ->
                    HomeCultureCard(
                        culture = culture,
                        backgroundColor = homeCulturePastelColors[index % homeCulturePastelColors.size],
                        onClick = { onCultureClick(culture) }
                    )
                }
            }
        }
    }
}

@Composable
fun HomeCultureCard(
    culture: HomeCultureUi,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = "file:///android_asset/stickers/categories/${culture.name.lowercase()}.png",
                contentDescription = null,
                modifier = Modifier.width(110.dp)
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = culture.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = culture.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Black,
                    maxLines = 2
                )
            }
        }
    }
}