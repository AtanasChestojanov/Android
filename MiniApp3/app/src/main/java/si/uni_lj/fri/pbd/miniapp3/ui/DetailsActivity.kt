package si.uni_lj.fri.pbd.miniapp3.ui

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import si.uni_lj.fri.pbd.miniapp3.DetailsViewModel
import si.uni_lj.fri.pbd.miniapp3.R
import si.uni_lj.fri.pbd.miniapp3.databinding.ActivityDetailsBinding
import si.uni_lj.fri.pbd.miniapp3.models.Mapper
import si.uni_lj.fri.pbd.miniapp3.models.RecipeDetailsIM
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class DetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailsBinding
    private lateinit var detailsViewModel: DetailsViewModel
    private var isFavorite = false // Track whether the recipe is a favorite

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        var detali = binding.details
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.details)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        detailsViewModel = ViewModelProvider(this)[DetailsViewModel::class.java]

        // Get the recipeId from the Intent
        val recipeId = intent.getStringExtra("RECIPE_ID") ?: return

        val fromSearch = intent.getBooleanExtra("FROM_SEARCH_FRAGMENT", false)
        recipeId?.let {
            if (!fromSearch) {
                Log.d("DetailsFragment", "from favorites = true")
                isFavorite = true
                binding.buttonFavorite.text = "Remove from Favourites"
                detailsViewModel.getRecipeDetailsFromDatabase(it) // Fetch from database
            } else {
                Log.d("DetailsFragment", "from favorites = false")
                isFavorite = false
                binding.buttonFavorite.text = "Add to Favourites"
                detailsViewModel.getRecipeDetails(it)
            }
        }

        detailsViewModel.recipeDetails.observe(this, Observer { recipeDetails ->
//            updateUI(recipeDetails)
            recipeDetails?.let { updateUI(it) }
        })

        binding.buttonFavorite.setOnClickListener {
            val recipeDetailsIM = detailsViewModel.recipeDetails.value
            if (binding.buttonFavorite.text == "Add to Favourites") {
                // Remove from favorites
                detailsViewModel.recipeDetails.observe(this, Observer { recipeDetails ->
                    val recipeToAdd: RecipeDetailsIM? = recipeDetails
                    if (recipeToAdd != null) {
                        detailsViewModel.addToFavourites(recipeToAdd)
                    }
                })

                binding.buttonFavorite.text = "Remove from Favourites"
            } else {
                detailsViewModel.recipeDetails.observe(this, Observer { recipeDetails ->
                    val recipeToRemove: RecipeDetailsIM? = recipeDetails
                    if (recipeToRemove != null) {
                        detailsViewModel.removeFromFavourites(recipeToRemove)
                    }
                })
                binding.buttonFavorite.text = "Add to Favourites"
            }
            isFavorite = !isFavorite
        }

    }

    private fun loadImageFromUrl(imageUrl: String?) {
        if (imageUrl == null) return
        if (internetConnection.isInternetConnected(this)) {
            Glide.with(this)
                .load(imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(binding.imageViewRecipe)
        } else {
            Glide.with(this)
                .load(imageUrl)
                .onlyRetrieveFromCache(true)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(binding.imageViewRecipe)
        }
    }

    private fun updateUI(recipeDetails: RecipeDetailsIM) {
        val imageView: ImageView = binding.imageViewRecipe
        val ingredientsTextView: TextView = binding.textViewIngredients
        val instructionsTextView: TextView = binding.textViewInstructions

        ingredientsTextView.text = ingredientList(recipeDetails)
        loadImageFromUrl(recipeDetails.strMealThumb)
        instructionsTextView.text = recipeDetails.strInstructions

//        binding.buttonFavorite.text = if (recipeDetails.isFavorite == true) "Remove from Favorites" else "Add to Favourites"
    }


    private fun ingredientList(recipeDetails: RecipeDetailsIM): String {
        val ingredients = mutableListOf<String>()

        for (i in 1..20) {
            val ingredient = recipeDetails.getIngredient(i)
            val measure = recipeDetails.getMeasure(i)

            if (!ingredient.isNullOrEmpty()) {
                ingredients.add("$ingredient: $measure")
            }
        }

        return ingredients.joinToString("\n")
    }

    private fun RecipeDetailsIM.getIngredient(index: Int): String? {
        return when (index) {
            1 -> strIngredient1
            2 -> strIngredient2
            3 -> strIngredient3
            4 -> strIngredient4
            5 -> strIngredient5
            6 -> strIngredient6
            7 -> strIngredient7
            8 -> strIngredient8
            9 -> strIngredient9
            10 -> strIngredient10
            11 -> strIngredient11
            12 -> strIngredient12
            13 -> strIngredient13
            14 -> strIngredient14
            15 -> strIngredient15
            16 -> strIngredient16
            17 -> strIngredient17
            18 -> strIngredient18
            19 -> strIngredient19
            20 -> strIngredient20
            else -> null
        }
    }

    private fun RecipeDetailsIM.getMeasure(index: Int): String? {
        return when (index) {
            1 -> strMeasure1
            2 -> strMeasure2
            3 -> strMeasure3
            4 -> strMeasure4
            5 -> strMeasure5
            6 -> strMeasure6
            7 -> strMeasure7
            8 -> strMeasure8
            9 -> strMeasure9
            10 -> strMeasure10
            11 -> strMeasure11
            12 -> strMeasure12
            13 -> strMeasure13
            14 -> strMeasure14
            15 -> strMeasure15
            16 -> strMeasure16
            17 -> strMeasure17
            18 -> strMeasure18
            19 -> strMeasure19
            20 -> strMeasure20
            else -> null
        }
    }

}
