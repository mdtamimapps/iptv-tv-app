package com.example.myiptvtv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CategoryAdapter(
    private val onSelect: (String) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.Holder>() {

    private var items: List<String> = emptyList()
    var selected: String = ALL
        private set

    fun submit(list: List<String>, selectedCategory: String) {
        items = list
        selected = selectedCategory
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val category = items[position]
        holder.label.text = category
        holder.label.isSelected = category == selected
        holder.itemView.setOnClickListener {
            selected = category
            notifyDataSetChanged()
            onSelect(category)
        }
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val label: TextView = view.findViewById(R.id.tvCategory)
    }

    companion object {
        const val ALL = "All"
        const val FAVORITES = "★ Favorites"
        const val RECENT = "Recently Watched"
    }
}
