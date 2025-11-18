package si.uni_lj.fri.pbd.miniapp3.ui.search

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import si.uni_lj.fri.pbd.miniapp3.adapter.RecyclerViewAdapter
import si.uni_lj.fri.pbd.miniapp3.adapter.SpinnerAdapter
import si.uni_lj.fri.pbd.miniapp3.databinding.FragmentSearchBinding

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SearchViewModel
    private lateinit var recyclerViewAdapter: RecyclerViewAdapter
    private lateinit var spinnerAdapter: SpinnerAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(SearchViewModel::class.java)

//        viewModel.loadIngredients()

        setupSpinner()
        setupRecyclerView()
        val progressBar = binding.progressBar
        val swipeRefresh = binding.swipeRefresh

        viewModel.loadIngredients()

        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                Log.e("SearchFragment", "Error: $it")}
        }

        return binding.root
    }

    private fun setupSpinner() {
        spinnerAdapter = SpinnerAdapter(requireContext(), viewModel.ingredients.value ?: emptyList())
        binding.spinner.adapter = spinnerAdapter
        viewModel.ingredients.observe(viewLifecycleOwner) { ingredients ->
            Log.d("SearchFragment", "Ingredients updated: $ingredients")
            spinnerAdapter.setIngredients(ingredients)

            // Set the spinner item selected listener
            binding.spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
//                val selectedIngredient = parent?.getItemAtPosition(position).toString()
                    val selectedIngredient = ingredients[position]
                    Log.d("SearchFragment", "Selected ingredient: $selectedIngredient")
                    viewModel.searchRecipes(selectedIngredient)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }
        }


    }

    private fun setupRecyclerView() {
        recyclerViewAdapter = RecyclerViewAdapter(requireContext(), ArrayList(), true)

        binding.recyclerView.layoutManager = GridLayoutManager(context, 2)
        binding.recyclerView.adapter = recyclerViewAdapter

        val progressBar = binding.progressBar
        val swipeRefresh = binding.swipeRefresh

        viewModel.recipes.observe(viewLifecycleOwner) { recipes ->
            Log.d("SearchFragment", "Recipes updated: $recipes")
            recyclerViewAdapter.setRecipes(recipes)
            binding.progressBar.visibility = View.GONE
//            binding.swipeRefresh.isRefreshing = false
        }


        swipeRefresh.setOnRefreshListener {
            val selectedIngredient = binding.spinner.selectedItem as String
//            if (selectedIngredient.isNotEmpty()) {
            viewModel.searchRecipes(selectedIngredient)
//            viewModel.updateRecipes(recipes)
            binding.swipeRefresh.isRefreshing = false
//            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
