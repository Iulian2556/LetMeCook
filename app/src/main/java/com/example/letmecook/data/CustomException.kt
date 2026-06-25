package com.example.letmecook.data

class CustomException(message: String? = null, cause: Throwable? = null, val cod: String? = null) : Exception(message, cause)