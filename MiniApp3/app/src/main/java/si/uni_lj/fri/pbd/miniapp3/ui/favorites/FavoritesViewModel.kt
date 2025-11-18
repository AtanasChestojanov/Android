package si.uni_lj.fri.pbd.miniapp3.ui.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import si.uni_lj.fri.pbd.miniapp3.database.entity.RecipeDetails
import si.uni_lj.fri.pbd.miniapp3.models.RecipeSummaryIM
import si.uni_lj.fri.pbd.miniapp3.repository.RecipeRepository

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecipeRepository(application)
//    val favoriteRecipes: LiveData<List<RecipeDetails>>? = repository.getFavoriteRecipes()

    var getAllRecipes: LiveData<List<RecipeDetails>>? = null
    var getFavourites: LiveData<List<RecipeDetails>>? = null


    init {
        getAllRecipes = repository.allRecipes
        getFavourites = repository.favouriteRecipes
    }


}
