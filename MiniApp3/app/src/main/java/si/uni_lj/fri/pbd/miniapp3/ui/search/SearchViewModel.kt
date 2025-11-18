package si.uni_lj.fri.pbd.miniapp3.ui.search

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import si.uni_lj.fri.pbd.miniapp3.database.entity.RecipeDetails
import si.uni_lj.fri.pbd.miniapp3.models.RecipeSummaryIM
import si.uni_lj.fri.pbd.miniapp3.repository.RecipeRepository

//class SearchViewModel(private val repository: RecipeRepository) : ViewModel() {
class SearchViewModel(application: Application?) : AndroidViewModel(application!!) {
    private val repository = RecipeRepository(application)

    private val _recipes = MutableLiveData<List<RecipeSummaryIM>>()
    val recipes: LiveData<List<RecipeSummaryIM>> = _recipes

    private val _ingredients = MutableLiveData<List<String>>()
    val ingredients: LiveData<List<String>> = _ingredients

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init{
        loadIngredients()
    }

    fun loadIngredients() {
        viewModelScope.launch {
            try {
                Log.d("SearchViewModel", "Loading ingredients")
                val ingredientsList = repository.getIngredients().mapNotNull { it }
                _ingredients.value = ingredientsList
                Log.d("SearchViewModel", "Loaded ingredients: $ingredientsList")
                _error.value = null
            } catch (e: Exception) {
                Log.e("SearchViewModel", "Error loading ingredients", e)
                _error.value = (e.message)
            }
        }
    }


    fun searchRecipes(ingredient: String) {
        viewModelScope.launch {
            try {
                Log.d("SearchViewModel", "Searching recipes for ingredient: $ingredient")
                _recipes.value = repository.searchRecipes(ingredient)
                Log.d("SearchViewModel", "Found recipes: $repository.searchRecipes(ingredient)")
                _error.value = null
            } catch (e: Exception) {
                Log.e("SearchViewModel", "Error searching recipes", e)
                _error.value = e.message
            }
        }
    }

    fun updateRecipes(recipeDetails: List<RecipeDetails>) {
        val recipeSummaries = recipeDetails.map {
            RecipeSummaryIM(
                idMeal = it.idMeal ?: "",
                strMeal = it.strMeal ?: "",
                strMealThumb = it.strMealThumb ?: ""
            )
        }
        _recipes.postValue(recipeSummaries)
    }
}
