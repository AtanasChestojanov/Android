package si.uni_lj.fri.pbd.miniapp3.ui.favorites

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import si.uni_lj.fri.pbd.miniapp3.R
import si.uni_lj.fri.pbd.miniapp3.adapter.RecyclerViewAdapter
import si.uni_lj.fri.pbd.miniapp3.database.entity.RecipeDetails
import si.uni_lj.fri.pbd.miniapp3.databinding.FragmentFavoritesBinding
import si.uni_lj.fri.pbd.miniapp3.databinding.FragmentSearchBinding
import si.uni_lj.fri.pbd.miniapp3.models.Mapper
import si.uni_lj.fri.pbd.miniapp3.models.RecipeSummaryIM


class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: FavoritesViewModel
    private lateinit var recyclerViewAdapter: RecyclerViewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(FavoritesViewModel::class.java)

        recyclerViewAdapter = RecyclerViewAdapter(requireContext(), listOf(), false)
        binding.recyclerView.layoutManager = GridLayoutManager(context,2)
        binding.recyclerView.adapter =  recyclerViewAdapter

        viewModel.getAllRecipes?.observe(viewLifecycleOwner) { recipes: List<RecipeDetails> ->
            val recipeSummaryList = Mapper.mapRecipeDetailsToRecipeSummaryImNew(recipes)
            recyclerViewAdapter.setRecipes(recipeSummaryList)
        }
    }




    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}