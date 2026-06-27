package com.newsapplication.adapters

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.newsapplication.databinding.ItemTrendingTagBinding

class TrendingAdapter(
    private val tags: List<String>,
    private val onTagClick: (String) -> Unit
) : RecyclerView.Adapter<TrendingAdapter.TagViewHolder>() {

    private val chipColors = listOf(
        "#E3F2FD" to "#1565C0",  // Light Blue
        "#FFF3E0" to "#E65100",  // Light Orange
        "#F3E5F5" to "#6A1B9A",  // Light Purple
        "#E8F5E9" to "#2E7D32",  // Light Green
        "#FFEBEE" to "#C62828",  // Light Red
        "#FFF9C4" to "#F57F17",  // Light Yellow
        "#E0F7FA" to "#00838F",  // Light Cyan
        "#FCE4EC" to "#AD1457",  // Light Pink
        "#EDE7F6" to "#4527A0"   // Light Indigo
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TagViewHolder {
        val binding = ItemTrendingTagBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TagViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TagViewHolder, position: Int) {
        holder.bind(tags[position], position)
    }

    override fun getItemCount(): Int = tags.size

    inner class TagViewHolder(
        private val binding: ItemTrendingTagBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(tag: String, position: Int) {
            val (bgColor, textColor) = chipColors[position % chipColors.size]

            binding.chipTag.apply {
                text = tag
                chipBackgroundColor = ColorStateList.valueOf(Color.parseColor(bgColor))
                setTextColor(Color.parseColor(textColor))
                chipStrokeColor = ColorStateList.valueOf(Color.parseColor(textColor))
            }

            binding.chipTag.setOnClickListener { onTagClick(tag) }
        }
    }
}