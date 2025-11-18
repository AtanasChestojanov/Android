package si.uni_lj.fri.pbd.miniapp3.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import si.uni_lj.fri.pbd.miniapp3.ImageLoadTask
import si.uni_lj.fri.pbd.miniapp3.R
import si.uni_lj.fri.pbd.miniapp3.models.RecipeSummaryIM
import si.uni_lj.fri.pbd.miniapp3.ui.DetailsActivity
import si.uni_lj.fri.pbd.miniapp3.ui.internetConnection

class RecyclerViewAdapter(
    private val context: Context,
    private var recipes: List<RecipeSummaryIM>,
    private val fromSearchFragment: Boolean
) : RecyclerView.Adapter<RecyclerViewAdapter.ViewHolder>() {

    @SuppressLint("NotifyDataSetChanged")
    fun setRecipes(recipes1: List<RecipeSummaryIM>) {
        recipes = recipes1
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_grid_item, parent, false)
        return ViewHolder(view)
    }

//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val binding = LayoutGridItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
//        return ViewHolder(binding)
//    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val recipe = recipes[position]
        holder.recipeTitle.text = recipe.strMeal
//        holder.recipeImage



//        ImageLoadTask(holder.recipeImage).execute(recipe.strMealThumb)

        val imgUrl = recipe.strMealThumb
        val imgView = holder.recipeImage
        if (internetConnection.isInternetConnected(context)) {
            Glide.with(context)
                .load(imgUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .override(500, 500)
                .into(imgView)
        } else {
            Glide.with(context)
                .load(imgUrl)
                .onlyRetrieveFromCache(true)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .override(500, 500)
                .into(imgView)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetailsActivity::class.java).apply {
                putExtra("RECIPE_ID", recipe.idMeal)
                putExtra("FROM_SEARCH_FRAGMENT", fromSearchFragment)
            }
            if(fromSearchFragment && internetConnection.isInternetConnected(context)) {
                context.startActivity(intent)
            } else if(!fromSearchFragment) {
                context.startActivity(intent)
            }
            else {
                Toast.makeText(context, "No network connection", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = recipes.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val recipeTitle: TextView = itemView.findViewById(R.id.text_view_content)
        val recipeImage: ImageView = itemView.findViewById(R.id.image_view)
    }
}
