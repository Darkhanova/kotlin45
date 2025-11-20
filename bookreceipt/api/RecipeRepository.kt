package com.example.bookreceipt.api

import com.example.bookreceipt.Category
import com.example.bookreceipt.Recipe
import com.example.bookreceipt.dao.AppDatabase
class RecipeRepository(
    private val db: AppDatabase
) {
    suspend fun fetchRecipesFromApi(limit: Int) =
        RetrofitInstance.api.getRecipes(limit)

    suspend fun fetchCategoriesFromApi() =
        RetrofitInstance.api.getCategories()

    suspend fun createRecipe(recipe: ApiRecipeCreate) =
        RetrofitInstance.api.createRecipe(recipe)


    suspend fun createCategory(category: ApiCategory) =
        RetrofitInstance.api.createCategory(category)

    suspend fun updateRecipe(id: String, recipe: ApiRecipe) =
        RetrofitInstance.api.updateRecipe(id, recipe)


    suspend fun deleteRecipe(id: String) =
        RetrofitInstance.api.deleteRecipe(id)

    suspend fun saveApiCategories(categories: List<ApiCategory>) {
        categories.forEach {
            val category = Category(
                id = it.id ?: error("API category id is null"),
                name = it.name
            )
            db.categoryDao().insert(category)
        }
    }


    suspend fun saveApiRecipes(recipes: List<ApiRecipe>) {
        recipes.forEach {
            val recipe = Recipe(
                id = it.id ?: error("API category id is null"),
                title = it.title,
                description = it.description,
                ingredients = it.ingredients,
                categoryId = it.categoryId
            )
            db.recipeDao().insert(recipe)
        }
    }


    suspend fun getLocalRecipes() = db.recipeDao().getAll()
    suspend fun getLocalCategories() = db.categoryDao().getAll()
}
