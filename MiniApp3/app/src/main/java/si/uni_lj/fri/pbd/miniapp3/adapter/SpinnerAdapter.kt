package si.uni_lj.fri.pbd.miniapp3.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import si.uni_lj.fri.pbd.miniapp3.R

class SpinnerAdapter(private val context: Context, private var ingredients: List<String>) : BaseAdapter() {

    fun setIngredients(ingredients: List<String>) {
        this.ingredients = ingredients
        notifyDataSetChanged()
    }

    override fun getCount(): Int = ingredients.size

    override fun getItem(position: Int): Any = ingredients[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.spinner_item, parent, false)
        val textView = view.findViewById<TextView>(R.id.text_view_spinner_item)
        textView.text = ingredients[position]
        return view
    }
}