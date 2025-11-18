package si.uni_lj.fri.pbd.miniapp3.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import si.uni_lj.fri.pbd.miniapp3.database.entity.RecipeDetails
import si.uni_lj.fri.pbd.miniapp3.models.RecipeSummaryIM

@Dao
interface RecipeDao {
    @Query("SELECT * FROM RecipeDetails WHERE idMeal = :idMeal LIMIT 1")
    fun getRecipeById(idMeal: String?): RecipeDetails?

    @Query("SELECT * FROM RecipeDetails WHERE " +
            "instr(',' || :ingredient || ',', ',' || strIngredient1 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient2 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient3 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient4 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient5 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient6 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient7 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient8 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient9 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient10 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient11 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient12 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient13 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient14 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient15 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient16 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient17 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient18 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient19 || ',') > 0 OR " +
            "instr(',' || :ingredient || ',', ',' || strIngredient20 || ',') > 0")
    fun searchRecipes(ingredient: String): LiveData<List<RecipeDetails>>


    @Query("SELECT * FROM RecipeDetails WHERE isFavorite = 1")
    fun getFavoriteRecipes(): LiveData<List<RecipeDetails>>

    @Insert
    fun insertFavourite(recipe: RecipeDetails)

    @Query("DELETE FROM RecipeDetails WHERE strMeal = :name")
    fun deleteFavourite(name: String)

    @get:Query("SELECT * FROM RecipeDetails")
    val getAllRecipes: LiveData<List<RecipeDetails>>
}
