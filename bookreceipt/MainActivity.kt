package com.example.bookreceipt

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bookreceipt.api.ApiCategory
import com.example.bookreceipt.dao.AppDatabase
import com.example.bookreceipt.api.ApiRecipe
import com.example.bookreceipt.api.ApiRecipeCreate
import com.example.bookreceipt.api.RecipeRepository
import com.example.bookreceipt.dao.CategoryDao
import com.example.bookreceipt.dao.RecipeDao
import com.example.bookreceipt.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    lateinit var recipeDao: RecipeDao
    lateinit var categoryDao: CategoryDao
    private lateinit var repository: RecipeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getInstance(this)
        recipeDao = db.recipeDao()
        categoryDao = db.categoryDao()

        repository = RecipeRepository(db)

        setupBottomNavMenu()

        if (savedInstanceState == null) {
            loadRecipes()
        }
    }


    private fun setupBottomNavMenu() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_recipes -> {
                    loadRecipes()
                    true
                }
                R.id.nav_add_recipe -> {
                    showAddEditRecipeFragment()
                    true
                }
                R.id.nav_add_category -> {
                    addCategory()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    fun loadRecipes() {
        lifecycleScope.launch {
            val recipes = recipeDao.getAll()
            loadFragment(RecipeFragment())

        }
    }

    fun addRecipe(recipe: ApiRecipeCreate) {
        lifecycleScope.launch {

            try {
                val created = repository.createRecipe(recipe)

                val saved = Recipe(
                    id = created.id!!,
                    title = created.title,
                    description = created.description,
                    ingredients = created.ingredients,
                    categoryId = created.categoryId
                )

                recipeDao.insert(saved)

                loadRecipes()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }



    fun updateRecipe(recipe: Recipe) {
        lifecycleScope.launch {

            repository.updateRecipe(
                recipe.id,
                ApiRecipe(
                    title = recipe.title,
                    description = recipe.description,
                    ingredients = recipe.ingredients,
                    categoryId = recipe.categoryId
                )
            )

            recipeDao.update(recipe)

            loadRecipes()
        }
    }


    fun deleteRecipe(recipe: Recipe) {
        lifecycleScope.launch {

            repository.deleteRecipe(recipe.id)

            recipeDao.delete(recipe)

            loadRecipes()
        }
    }


    fun showRecipeDetail(recipe: Recipe) {
        val fragment = DetailFragment.newInstance(recipe)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    fun showAddEditRecipeFragment(recipe: Recipe? = null) {
        val fragment = AddEditRecipeFragment.newInstance(recipe)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    suspend fun getCategories(): List<Category> {
        return categoryDao.getAll()
    }

    fun addCategory(category: Category) {
        lifecycleScope.launch {
            categoryDao.insert(category)
        }
    }

    private fun addCategory() {
        val editText = EditText(this)

        AlertDialog.Builder(this)
            .setTitle("Добавить категорию")
            .setMessage("Введите название категории")
            .setView(editText)
            .setPositiveButton("Добавить") { _, _ ->
                val name = editText.text.toString().trim()
                if (name.isNotEmpty()) {

                    lifecycleScope.launch {

                        val created = repository.createCategory(
                            ApiCategory(
                                name = name
                            )
                        )

                        categoryDao.insert(
                            Category(
                                id = created.id!!,
                                name = created.name
                            )
                        )
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }


}
