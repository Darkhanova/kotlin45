package com.example.bookreceipt.api

data class ApiRecipeCreate(
    val title: String,
    val description: String,
    val ingredients: String,
    val categoryId: String
)
