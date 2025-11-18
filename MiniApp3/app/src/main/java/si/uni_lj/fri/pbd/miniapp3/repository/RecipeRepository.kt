package si.uni_lj.fri.pbd.miniapp3.repository

import android.app.Application
import android.util.Log
import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import si.uni_lj.fri.pbd.miniapp3.database.Database
import si.uni_lj.fri.pbd.miniapp3.database.entity.RecipeDetails
import si.uni_lj.fri.pbd.miniapp3.models.Mapper
import si.uni_lj.fri.pbd.miniapp3.models.RecipeDetailsIM
import si.uni_lj.fri.pbd.miniapp3.models.RecipeSummaryIM
import si.uni_lj.fri.pbd.miniapp3.models.dto.IngredientsDTO
import si.uni_lj.fri.pbd.miniapp3.models.dto.RecipeDetailsDTO
import si.uni_lj.fri.pbd.miniapp3.rest.RestAPI
import si.uni_lj.fri.pbd.miniapp3.rest.ServiceGenerator
import java.io.IOException

class RecipeRepository(application: Application?) {

    private val database = application?.let { Database.getDatabase(it.applicationContext) }
    private val recipeDao = database?.recipeDao()
    private val restAPI: RestAPI = ServiceGenerator.createService(RestAPI::class.java)

    suspend fun getRecipeDetailsById(idMeal: String): RecipeDetails? {
        return withContext(Dispatchers.IO) {
            recipeDao?.getRecipeById(idMeal)
        }
    }

    var allRecipes: LiveData<List<RecipeDetails>>? = null
    var favouriteRecipes: LiveData<List<RecipeDetails>>? = null
    init {
        allRecipes = recipeDao?.getAllRecipes
        favouriteRecipes = recipeDao?.getFavoriteRecipes()
    }


    suspend fun getAllIngredients(): IngredientsDTO? {
        return restAPI.allIngredients?.execute()?.body()
    }

    suspend fun getIngredients(): List<String> {
        Log.d("RecipeRepo", "Fetching ingredients")
        return withContext(Dispatchers.IO) {
            try {
                val response = restAPI.allIngredients.execute()
                if (response.isSuccessful) {
//                    response.body()?.meals?.mapNotNull { it.strIngredient } ?: emptyList()
                    val ingredients = response.body()?.meals?.mapNotNull { it.strIngredient } ?: emptyList()
                    Log.d("RecipeRepo", "Fetched ingredients: $ingredients")
                    return@withContext ingredients
                } else {
                    Log.e("RecipeRepo", "Error fetching data: ${response.code()}")
                    throw ApiException("Error fetching data: ${response.code()}")
                }
            } catch (e: IOException) {
                Log.e("RecipeRepo", "Network error", e)
                throw NoNetworkException("Network error")
            } catch (e: HttpException) {
                Log.e("RecipeRepo", "Error fetching data: ${e.code()}", e)
                throw ApiException("Error fetching data: ${e.code()}")
            }
        }
    }

    fun getFavoriteRecipes(): LiveData<List<RecipeDetails>>? {
        return recipeDao?.getFavoriteRecipes()
    }

    fun addFavourite(newRecipeIM: RecipeDetailsIM) {
        val newRecipe = Mapper.mapRecipeDetailsImToRecipeDetails(newRecipeIM)
        Database.databaseWriteExecutor.execute {
            recipeDao?.insertFavourite(newRecipe)
        }
    }

    fun removeFavourite(recipe: RecipeDetailsIM) {
        val name = recipe.strMeal
        if (name != null) {
            Database.databaseWriteExecutor.execute {
                recipeDao?.deleteFavourite(name)
            }
        }
    }

    suspend fun searchRecipes(ingredient: String): List<RecipeSummaryIM> {
        return withContext(Dispatchers.IO) {
            try {
                val response = restAPI.getRecipesByMainIngredient(ingredient).execute()
                if (response.isSuccessful) {
                    response.body()?.meals?.map { Mapper.mapRecipeDetailsToRecipeSummaryIm(it) } ?: emptyList()
                } else {
                    throw ApiException("Error fetching data: ${response.code()}")
                }
            } catch (e: IOException) {
                throw NoNetworkException("No network available")
            } catch (e: HttpException) {
                throw ApiException("Error fetching data: ${e.code()}")
            }
        }
    }

    suspend fun getRecipeDetails(recipe: String): RecipeDetailsDTO? {
        return withContext(Dispatchers.IO) {
            try {
                val response = restAPI.getRecipeDetailsById(recipe).execute()
                if (response.isSuccessful) {
                    response.body()?.meals?.firstOrNull()
                } else { throw ApiException("Error fetching data: ${response.code()}") }
            } catch (e: IOException) {
                throw NoNetworkException("No network available")
            } catch (e: HttpException) {
                throw ApiException("Error fetching data: ${e.code()}")
            }
        }
    }

    suspend fun getRecipeDetailsFromDatabase(recipe: String): RecipeDetails? {
        return withContext(Dispatchers.IO) {
            recipeDao?.getRecipeById(recipe)
        }
    }

}

class ApiException(message: String) : Exception(message)
class NoNetworkException(message: String) : Exception(message)