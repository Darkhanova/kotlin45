package com.example.bookreceipt

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.bookreceipt.api.ApiCategory
import com.example.bookreceipt.api.ApiRecipe
import com.example.bookreceipt.api.ApiCategoryResponse
import com.example.bookreceipt.api.RecipeRepository
import com.example.bookreceipt.api.ApiRecipeResponse
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.Response

class RecipeViewModel(
    app: Application,
    private val repository: RecipeRepository
) : AndroidViewModel(app) {

    val apiRecipes = MutableLiveData<Resource<ApiRecipeResponse>>()
    val apiCategoriesStatus = MutableLiveData<Resource<Unit>>()
    val apiSyncStatus = MutableLiveData<Resource<Unit>>()

    fun syncAll(limit: Int = 100) = viewModelScope.launch {
        apiSyncStatus.postValue(Resource.Loading())

        if (!hasInternetConnection()) {
            apiSyncStatus.postValue(Resource.Error("Нет подключения к интернету"))
            return@launch
        }

        try {
            loadCategories()

            val response = repository.fetchRecipesFromApi(limit)
            val result = handleRecipeResponse(response)

            if (result is Resource.Success) {
                repository.saveApiRecipes(result.data!!.recipes)
                apiSyncStatus.postValue(Resource.Success(Unit))
            } else {
                apiSyncStatus.postValue(Resource.Error("Ошибка загрузки рецептов"))
            }

        } catch (e: Throwable) {
            apiSyncStatus.postValue(Resource.Error("Ошибка синхронизации"))
        }
    }

    fun loadCategories() = viewModelScope.launch {
        apiCategoriesStatus.postValue(Resource.Loading())

        try {
            if (hasInternetConnection()) {
                val response = repository.fetchCategoriesFromApi()

                if (response.isSuccessful && response.body() != null) {
                    val categories = response.body()!!.categories
                    repository.saveApiCategories(categories)
                    apiCategoriesStatus.postValue(Resource.Success(Unit))
                } else {
                    apiCategoriesStatus.postValue(Resource.Error("Ошибка загрузки категорий"))
                }
            } else {
                apiCategoriesStatus.postValue(Resource.Error("Нет подключения к интернету"))
            }

        } catch (e: Throwable) {
            apiCategoriesStatus.postValue(Resource.Error("Ошибка сети"))
        }
    }

    fun loadRecipes(limit: Int = 100) = viewModelScope.launch {
        apiRecipes.postValue(Resource.Loading())

        try {
            if (hasInternetConnection()) {
                val response = repository.fetchRecipesFromApi(limit)
                apiRecipes.postValue(handleRecipeResponse(response))
            } else {
                apiRecipes.postValue(Resource.Error("Нет подключения к интернету"))
            }
        } catch (e: Throwable) {
            when (e) {
                is IOException -> apiRecipes.postValue(Resource.Error("Ошибка сети"))
                else -> apiRecipes.postValue(Resource.Error("Ошибка загрузки"))
            }
        }
    }

    private fun handleRecipeResponse(
        response: Response<ApiRecipeResponse>
    ): Resource<ApiRecipeResponse> {
        return if (response.isSuccessful && response.body() != null) {
            Resource.Success(response.body()!!)
        } else {
            Resource.Error(response.message())
        }
    }

    private fun hasInternetConnection(): Boolean {
        val cm = getApplication<Application>()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val net = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(net) ?: return false

        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }
}
