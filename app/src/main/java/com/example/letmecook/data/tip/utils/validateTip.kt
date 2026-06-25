package com.example.letmecook.data.tip.utils

import com.example.letmecook.data.tip.Tip

fun validateTip(tip: Tip): TipValidation {
    var validation = TipValidation()
    
    val content = tip.content.trim()

    if (content.isBlank() || content.length > 150) {
        validation = validation.copy(contentError = "Comment cannot be empty or longer than 150 characters")
    }

    return validation
}
