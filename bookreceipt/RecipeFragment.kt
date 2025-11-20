package com.example.bookreceipt

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bookreceipt.api.RecipeRepository
import com.example.bookreceipt.dao.AppDatabase
import com.example.bookreceipt.Category
import kotlinx.coroutines.launch

class RecipeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar

    private lateinit var adapter: RecipeAdapter
    lateinit var viewModel: RecipeViewModel

    private var categories: List<Category> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_recipe, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        progressBar = view.findViewById(R.id.progressBar)

        val repository = RecipeRepository(AppDatabase.getInstance(requireContext()))
        viewModel = ViewModelProvider(
            this,
            RecipeViewModelFactory(requireActivity().application, repository)
        )[RecipeViewModel::class.java]

        // Адаптер
        adapter = RecipeAdapter(
            recipeList = emptyList(),
            categoryList = emptyList()
        ) { recipe ->
            (activity as MainActivity).showRecipeDetail(recipe)
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Наблюдения
        viewModel.apiCategoriesStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> progressBar.visibility = View.VISIBLE
                is Resource.Success -> {
                    progressBar.visibility = View.GONE
                    loadLocalCategories()
                }
                is Resource.Error -> progressBar.visibility = View.GONE
            }
        }

        viewModel.apiRecipes.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> progressBar.visibility = View.VISIBLE
                is Resource.Success -> {
                    progressBar.visibility = View.GONE
                    loadLocalRecipes()
                }
                is Resource.Error -> progressBar.visibility = View.GONE
            }
        }

        viewModel.syncAll()
    }

    private fun loadLocalCategories() {
        viewLifecycleOwner.lifecycleScope.launch {
            val dao = AppDatabase.getInstance(requireContext()).categoryDao()
            categories = dao.getAll()
            loadLocalRecipes()
        }
    }

    private fun loadLocalRecipes() {
        viewLifecycleOwner.lifecycleScope.launch {
            val dao = AppDatabase.getInstance(requireContext()).recipeDao()
            val recipes = dao.getAll()
            adapter.updateList(recipes, categories)
        }
    }
}
