package com.example.letmecook.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.letmecook.R
import com.example.letmecook.model.*

class SingleRecipeViewModel : ViewModel() {
    private val cristiano = UserPreview(
        id = 1,
        fullname = "Cristiano",
        imageRes = R.drawable.ronaldo
    )

    private val jack = UserPreview(
        id = 2,
        fullname = "Jack",
        imageRes = R.drawable.jack
    )

    private val maria = UserPreview(
        id = 3,
        fullname = "Maria",
        imageRes = R.drawable.maria
    )

    val recipe by mutableStateOf(SingleRecipe(
        id = 1,
        title = "Spaghetti Carbonara",
        image = R.drawable.carbonara,
        time = 30,
        cost = RecipeCost.MEDIUM,
        difficulty = RecipeDifficulty.MEDIUM,
        author = cristiano,
        description = "Do you want to prepare real creamy carbonara, as per the Roman tradition? " +
                "Just a few ingredients are enough to prepare this first course: crispy bacon, " +
                "egg yolks, Pecorino Romano and black pepper",
        servings = 4,
        ingredients = listOf(
            IngredientItem(
                name = "Spaghetti",
                amount = IngredientAmount.Numeric(value = 320.0, unit = IngredientUnit.G)
            ),
            IngredientItem(
                name = "Yolk",
                amount = IngredientAmount.Numeric(value = 6.0)
            ),
            IngredientItem(
                name = "Black pepper",
                amount = IngredientAmount.Textual(text = "Just enough")
            ),
            IngredientItem(
                name = "Guanciale",
                amount = IngredientAmount.Numeric(value = 150.0, unit = IngredientUnit.G)
            ),
            IngredientItem(
                name = "Pecorino Romano",
                amount = IngredientAmount.Numeric(value = 50.0, unit = IngredientUnit.G)
            )
        ),
        steps = listOf(
            StepItem(
                description = "To prepare spaghetti carbonara, start by placing a pan with " +
                        "salted water on the heat to cook the pasta. In the meantime, remove " +
                        "the rind from the bacon and cut it first into slices and then into strips " +
                        "about 1cm thick."
            ),
            StepItem(
                description = "Pour the pieces of bacon into a non-stick pan and brown for about " +
                        "10 minutes over medium-high heat, be careful not to burn it otherwise it " +
                        "will release too strong an aroma. In the meantime, dip the spaghetti in " +
                        "boiling water and cook them al dente. Meanwhile, pour the egg yolks into " +
                        "a bowl"
            ),
            StepItem(
                description = "Add the Pecorino and season with black pepper. Mix everything with " +
                        "a hand whisk until you obtain a smooth cream"
            ),
            StepItem(
                description = "Meanwhile the bacon will be cooked; turn off the heat and use a " +
                        "ladle to remove it from the pan, leaving the cooking juices inside the " +
                        "pan itself. Transfer the bacon to a small bowl and keep it aside. Pour a " +
                        "ladle of pasta water into the pan, together with the bacon fat"
            ),
            StepItem(
                description = "Drain the pasta al dente directly into the pan with the cooking juices. " +
                        "Sauté it briefly to flavor it.  Remove from the heat and pour the egg and " +
                        "Pecorino mixture into the pan. Stir quickly to combine"
            ),
            StepItem(
                description = "To make it very creamy, if needed, you can add a little pasta cooking " +
                        "water. Add the bacon, mix one last time and serve the spaghetti carbonara " +
                        "immediately, adding more pecorino on the surface and a pinch of black pepper"
            )
        ),
        tips = listOf(
            TipItem(
                author = cristiano,
                tip = "If you don't have the guanciale you can use the bacon instead"
            ),
            TipItem(
                author = jack,
                tip = "If the taste of the egg yolk is too strong, you can also use the whole egg"
            )
        ),
        reviews = listOf(
            ReviewItem(
                author = maria,
                review = "Spettacolare",
                timeLabel = "2 hr ago",
                rating = 5
            ),
            ReviewItem(
                author = jack,
                review = "Ci sta",
                timeLabel = "1 hr ago",
                rating = 3,
                answers = listOf(
                    ReviewReply(
                        author = cristiano,
                        text = "Solo 3 stelle?",
                        timeLabel = "30 minutes ago",
                    )
                )
            ),
            ReviewItem(
                author = maria,
                review = "Bene",
                timeLabel = "1 hr ago",
                rating = 4,
                image = R.drawable.carbonara
            ),
            /*
            ReviewItem(
                author = cristiano,
                review = "Golosa",
                timeLabel = "10 minutes ago",
                rating = 5
            )
             */
        )
    ))
}