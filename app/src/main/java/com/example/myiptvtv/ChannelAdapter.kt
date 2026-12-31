package com.example.myiptvtv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ChannelAdapter(
    private val isFavorite: (Channel) -> Boolean,
    private val onClick: (Channel) -> Unit,
    private val onLongClick: (Channel) -> Unit
) : RecyclerView.Adapter<ChannelAdapter.Holder>() {

    private var items: List<Channel> = emptyList()

    fun submit(list: List<Channel>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_channel, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val channel = items[position]
        holder.name.text = channel.name
        holder.group.text = channel.group
        holder.fav.visibility = if (isFavorite(channel)) View.VISIBLE else View.GONE

        if (!channel.logoUrl.isNullOrBlank()) {
            Glide.with(holder.logo.context)
                .load(channel.logoUrl)
                .placeholder(android.R.drawable.ic_media_play)
                .error(android.R.drawable.ic_media_play)
                .into(holder.logo)
        } else {
            Glide.with(holder.logo.context).clear(holder.logo)
            holder.logo.setImageResource(android.R.drawable.ic_media_play)
        }

        holder.itemView.setOnClickListener { onClick(channel) }
        // Long-press (or long OK on a TV remote) toggles favorite.
        holder.itemView.setOnLongClickListener {
            onLongClick(channel)
            true
        }
        // Gentle scale-up when a card gets D-pad focus.
        holder.itemView.setOnFocusChangeListener { view, hasFocus ->
            val scale = if (hasFocus) 1.06f else 1.0f
            view.animate().scaleX(scale).scaleY(scale).setDuration(120).start()
        }
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val logo: ImageView = view.findViewById(R.id.ivLogo)
        val name: TextView = view.findViewById(R.id.tvName)
        val group: TextView = view.findViewById(R.id.tvGroup)
        val fav: TextView = view.findViewById(R.id.tvFav)
    }
}
