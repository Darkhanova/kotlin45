package com.example.bookreceipt.api
data class ApiRecipe(
    val id: String? = null,
    val title: String,
    val description: String,
    val ingredients: String,
    val categoryId: String
)
