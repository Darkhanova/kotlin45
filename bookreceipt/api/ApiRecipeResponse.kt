package com.example.bookreceipt.api

import com.example.bookreceipt.api.ApiRecipe

data class ApiRecipeResponse(
    val status: String,
    val recipes: List<ApiRecipe>
)