package com.example.smartlandmarks.ui.landmarks

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.smartlandmarks.R
import com.example.smartlandmarks.data.local.entity.LandmarkEntity
import com.example.smartlandmarks.databinding.ItemLandmarkBinding

class LandmarkAdapter(
    private val onVisitClick: (LandmarkEntity) -> Unit,
    private val onMapClick: (LandmarkEntity) -> Unit
) : ListAdapter<LandmarkEntity, LandmarkAdapter.LandmarkViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LandmarkViewHolder {
        val binding = ItemLandmarkBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LandmarkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LandmarkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LandmarkViewHolder(private val binding: ItemLandmarkBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LandmarkEntity) {
            binding.tvLandmarkTitle.text = item.title
            binding.tvScoreBadge.text = String.format("Score: %.1f", item.score)
            binding.tvVisitCount.text = "Visits: ${item.visitCount}"
            binding.tvAvgDistance.text = item.averageDistance?.let {
                String.format("Avg Dist: %.1f m", it)
            } ?: "Avg Dist: N/A"

            binding.tvCoordinates.text = String.format("Lat: %.4f, Lon: %.4f", item.latitude, item.longitude)

            // Dynamic score badge color calculation across list range
            val currentList = currentList
            val minScore = currentList.minOfOrNull { it.score } ?: 0.0
            val maxScore = currentList.maxOfOrNull { it.score } ?: 100.0
            val range = (maxScore - minScore).coerceAtLeast(0.1)

            val colorHex = when {
                item.score >= minScore + (range * 2.0 / 3.0) -> "#16A34A" // Green
                item.score >= minScore + (range / 3.0) -> "#EA580C"       // Orange
                else -> "#DC2626"                                        // Red
            }

            val badgeDrawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(Color.parseColor(colorHex))
            }
            binding.tvScoreBadge.background = badgeDrawable

            if (!item.image.isNullOrEmpty()) {
                binding.ivLandmarkImage.load(item.image) {
                    crossfade(true)
                    placeholder(R.color.divider)
                    error(R.color.divider)
                }
            } else {
                binding.ivLandmarkImage.setImageResource(R.color.divider)
            }

            binding.btnVisit.setOnClickListener { onVisitClick(item) }
            binding.btnMap.setOnClickListener { onMapClick(item) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<LandmarkEntity>() {
        override fun areItemsTheSame(oldItem: LandmarkEntity, newItem: LandmarkEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: LandmarkEntity, newItem: LandmarkEntity): Boolean {
            return oldItem == newItem
        }
    }
}
