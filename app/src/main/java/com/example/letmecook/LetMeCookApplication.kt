package com.example.letmecook

import android.app.Application
import android.util.Log
import com.example.letmecook.data.SeedData
import com.google.gson.Gson
import io.paperdb.Paper
import androidx.core.content.edit

class LetMeCookApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Paper.init(this)
        seedDatabase()
    }

    private fun seedDatabase() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val isFirstRun = prefs.getBoolean("is_first_run", true)

        if (isFirstRun) {
            try {
                val jsonString = assets.open("db_seed.json").bufferedReader().use { it.readText() }
                val seedData = Gson().fromJson(jsonString, SeedData::class.java)

                val userBook = Paper.book("users")
                seedData.users.forEach { user ->
                    userBook.write(user.id, user)
                }

                val ingredientBook = Paper.book("ingredients")
                seedData.ingredients.forEach { ingredient ->
                    ingredientBook.write(ingredient.id, ingredient)
                }

                val cultureBook = Paper.book("cultures")
                seedData.cultures.forEach { culture ->
                    cultureBook.write(culture.id, culture)
                }

                val typeBook = Paper.book("types")
                seedData.types.forEach { type ->
                    typeBook.write(type.id, type)
                }

                val dietaryRestrictionBook = Paper.book("dietaryRestrictions")
                seedData.dietaryRestrictions.forEach { dietaryRestriction ->
                    dietaryRestrictionBook.write(dietaryRestriction.id, dietaryRestriction)
                }

                val storingOptionBook = Paper.book("storingOptions")
                seedData.storingOptions.forEach { storingOption ->
                    storingOptionBook.write(storingOption.id, storingOption)
                }

                val recipeBook = Paper.book("recipes")
                seedData.recipes.forEach { recipe ->
                    recipeBook.write(recipe.id, recipe)
                }

                val tipBook = Paper.book("tips")
                seedData.tips.forEach { tip ->
                    tipBook.write(tip.id, tip)
                }

                val reviewBook = Paper.book("reviews")
                seedData.reviews.forEach { review ->
                    reviewBook.write(review.id, review)
                }

                prefs.edit { putBoolean("is_first_run", false) }
                Log.d("LetMeCookApplication", "Database seeded successfully")
            } catch (e: Exception) {
                Log.e("LetMeCookApplication", "Error seeding database", e)
            }
        }
    }
}
