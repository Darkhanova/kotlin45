package com.example.bookreceipt

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bookreceipt.api.ApiRecipe
import com.example.bookreceipt.api.ApiRecipeCreate
import com.example.bookreceipt.databinding.FragmentAddRecipeBinding
import kotlinx.coroutines.launch

class AddEditRecipeFragment : Fragment() {

    private var _binding: FragmentAddRecipeBinding? = null
    private val binding get() = _binding!!

    private var currentRecipe: Recipe? = null
    private var categoryList: List<Category> = emptyList()

    companion object {
        private const val ARG_RECIPE = "recipe"

        fun newInstance(recipe: Recipe? = null): AddEditRecipeFragment {
            val fragment = AddEditRecipeFragment()
            val args = Bundle().apply {
                putParcelable(ARG_RECIPE, recipe)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        currentRecipe = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable(ARG_RECIPE, Recipe::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable(ARG_RECIPE) as? Recipe
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddRecipeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            categoryList = (activity as MainActivity).getCategories()

            if (categoryList.isEmpty()) {
                Toast.makeText(requireContext(), "Сначала добавьте категорию!", Toast.LENGTH_LONG).show()
            }

            setupCategorySpinner()
            setupRecipeData()
        }

        binding.saveRecipeButton.setOnClickListener {
            saveRecipe()
        }
    }

    private fun setupCategorySpinner() {
        val categoryNames = categoryList.map { it.name }

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categoryNames
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.categorySpinner.adapter = spinnerAdapter

        currentRecipe?.let { recipe ->
            val index = categoryList.indexOfFirst { it.id == recipe.categoryId }
            if (index != -1) binding.categorySpinner.setSelection(index)
        }
    }

    private fun setupRecipeData() {
        currentRecipe?.let { recipe ->
            binding.recipeTitleEditText.setText(recipe.title)
            binding.recipeDescriptionEditText.setText(recipe.description)
            binding.recipeIngredientsEditText.setText(recipe.ingredients)
            binding.saveRecipeButton.text = "Сохранить изменения"
        } ?: run {
            binding.saveRecipeButton.text = "Добавить рецепт"
        }
    }

    private fun saveRecipe() {
        val title = binding.recipeTitleEditText.text.toString().trim()
        val description = binding.recipeDescriptionEditText.text.toString().trim()
        val ingredients = binding.recipeIngredientsEditText.text.toString().trim()

        if (title.isEmpty() || description.isEmpty() || ingredients.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните все поля!", Toast.LENGTH_SHORT).show()
            return
        }

        if (categoryList.isEmpty()) {
            Toast.makeText(requireContext(), "Добавьте категорию перед созданием рецепта", Toast.LENGTH_LONG).show()
            return
        }

        val selectedCategory = categoryList[binding.categorySpinner.selectedItemPosition]

        if (currentRecipe == null) {
            val newRecipe = ApiRecipeCreate(
                title = title,
                description = description,
                ingredients = ingredients,
                categoryId = selectedCategory.id
            )
            (activity as MainActivity).addRecipe(newRecipe)
        }


        else {
            val updatedRecipe = currentRecipe!!.copy(
                title = title,
                description = description,
                ingredients = ingredients,
                categoryId = selectedCategory.id
            )
            (activity as MainActivity).updateRecipe(updatedRecipe)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
