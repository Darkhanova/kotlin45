package com.example.bookreceipt

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bookreceipt.Category
import com.example.bookreceipt.databinding.ItemRecipeBinding

class RecipeAdapter(
    private var recipeList: List<Recipe>,
    private var categoryList: List<Category>,
    private val onItemClick: (Recipe) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    inner class RecipeViewHolder(private val binding: ItemRecipeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(recipe: Recipe) {
            binding.recipeTitleTextView.text = recipe.title

            val category = categoryList.find { it.id == recipe.categoryId }
            binding.recipeCategoryTextView.text =
                category?.name ?: "Без категории"

            binding.root.setOnClickListener {
                onItemClick(recipe)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        holder.bind(recipeList[position])
    }

    override fun getItemCount(): Int = recipeList.size

    fun updateList(newRecipes: List<Recipe>, newCategories: List<Category>) {
        recipeList = newRecipes
        categoryList = newCategories
        notifyDataSetChanged()
    }
}
