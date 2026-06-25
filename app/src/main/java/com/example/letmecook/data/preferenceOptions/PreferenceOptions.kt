package com.example.letmecook.data.preferenceOptions

data class PreferenceOptions (
    var dietaryRestrictions: Set<DietaryRestriction> = emptySet(),
    var types: Set<Type> = emptySet(),
    var cultures: Set<Culture> = emptySet(),
    var ingredients: Set<Ingredient> = emptySet(),
    var allergies: Set<Ingredient> = emptySet(),
    var storingOptions: Set<StoringOption> = emptySet(),

    var suggestedIngredients: Set<Ingredient> = emptySet(),
    var suggestedAllergies: Set<Ingredient> = emptySet()
)