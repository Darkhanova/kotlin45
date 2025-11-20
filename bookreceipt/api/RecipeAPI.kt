package com.example.bookreceipt.api

import retrofit2.Response
import retrofit2.http.*

interface RecipeAPI {

    @GET("recipes")
    suspend fun getRecipes(
        @Query("limit") limit: Int = 100
    ): Response<ApiRecipeResponse>

    @GET("categories")
    suspend fun getCategories(): Response<ApiCategoryResponse>

    @POST("recipes")
    suspend fun createRecipe(@Body recipe: ApiRecipeCreate): ApiRecipe


    @POST("categories")
    suspend fun createCategory(@Body category: ApiCategory): ApiCategory



    @PUT("recipes/{id}")
    suspend fun updateRecipe(
        @Path("id") id: String,
        @Body recipe: ApiRecipe
    ): Response<ApiRecipe>


    @DELETE("recipes/{id}")
    suspend fun deleteRecipe(
        @Path("id") id: String
    ): Response<Unit>
}
