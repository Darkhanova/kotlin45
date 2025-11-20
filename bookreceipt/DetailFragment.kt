package com.example.bookreceipt

import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.bookreceipt.databinding.FragmentDetailBinding
import android.app.AlertDialog

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private var currentRecipe: Recipe? = null

    companion object {
        private const val ARG_RECIPE = "recipe"

        fun newInstance(recipe: Recipe): DetailFragment {
            val fragment = DetailFragment()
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
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentRecipe?.let { recipe ->
            binding.detailTitleTextView.text = recipe.title
            binding.detailDescriptionTextView.text = recipe.description
            binding.detailIngredientsTextView.text = recipe.ingredients

            binding.editButton.setOnClickListener {
                (activity as MainActivity).showAddEditRecipeFragment(recipe)
            }

            binding.deleteButton.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Удалить рецепт")
                    .setMessage("Вы уверены, что хотите удалить этот рецепт?")
                    .setPositiveButton("Да") { _, _ ->
                        (activity as MainActivity).deleteRecipe(recipe)
                    }
                    .setNegativeButton("Нет", null)
                    .show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}