package si.uni_lj.fri.pbd.miniapp3

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import si.uni_lj.fri.pbd.miniapp3.models.Mapper
import si.uni_lj.fri.pbd.miniapp3.models.RecipeDetailsIM
import si.uni_lj.fri.pbd.miniapp3.repository.RecipeRepository

class DetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RecipeRepository(application)
    private val _recipeDetails = MutableLiveData<RecipeDetailsIM?>()
    val recipeDetails: LiveData<RecipeDetailsIM?> get() = _recipeDetails

    fun getRecipeDetails(recipeId: String) {
        viewModelScope.launch {
            val detailsDTO = repository.getRecipeDetails(recipeId)
            if(detailsDTO != null) {
                _recipeDetails.value =
                    detailsDTO.let { Mapper.mapRecipeDetailsDtoToRecipeDetailsIm(null, it) }
            }
        }
    }

    fun getRecipeDetailsFromDatabase(recipeId: String) {
        viewModelScope.launch {
            val recipeDetails = repository.getRecipeDetailsFromDatabase(recipeId)
            val recipeDetailsIM = recipeDetails?.let{
                Mapper.mapRecipeDetailsToRecipeDetailsIm(true, it)
            }
            _recipeDetails.postValue(recipeDetailsIM)
        }
    }

    fun addToFavourites(newRecipeIM: RecipeDetailsIM) {
//        val detailsDTO = repository.getRecipeDetails(recipeId)
        viewModelScope.launch {
            repository.addFavourite(newRecipeIM)
        }
    }

    fun removeFromFavourites(newRecipeIM: RecipeDetailsIM) {
//        val detailsDTO = repository.getRecipeDetails(recipeId)
        viewModelScope.launch {
            repository.removeFavourite(newRecipeIM)
        }
    }

}
