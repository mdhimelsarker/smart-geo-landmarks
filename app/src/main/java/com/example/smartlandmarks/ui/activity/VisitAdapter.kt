package com.example.smartlandmarks.ui.activity

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlandmarks.data.local.entity.VisitEntity
import com.example.smartlandmarks.databinding.ItemVisitBinding
import java.text.SimpleDateFormat
import java.util.*

class VisitAdapter : ListAdapter<VisitEntity, VisitAdapter.VisitViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitViewHolder {
        val binding = ItemVisitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VisitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VisitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class VisitViewHolder(private val binding: ItemVisitBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        fun bind(item: VisitEntity) {
            binding.tvVisitLandmarkTitle.text = item.landmarkTitle
            binding.tvVisitDate.text = dateFormat.format(Date(item.visitTime))

            binding.tvVisitDistance.text = item.distance?.let {
                String.format("Distance: %.2f m", it)
            } ?: if (item.status == "done") "Distance: N/A" else "Distance: Calculating..."

            binding.tvVisitJobId.text = item.jobId?.let { "Job ID: $it" } ?: "Job ID: Pending Sync"

            val statusText = when (item.status) {
                "done" -> "Completed"
                "failed" -> "Failed (${item.errorMessage ?: "Error"})"
                "pending (queued offline)" -> "Queued Offline"
                else -> "Pending (Polling...)"
            }

            val statusColorHex = when (item.status) {
                "done" -> "#16A34A"                      // Green
                "failed" -> "#DC2626"                    // Red
                "pending (queued offline)" -> "#D97706"  // Amber
                else -> "#2563EB"                        // Blue
            }

            val badgeDrawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 20f
                setColor(Color.parseColor(statusColorHex))
            }

            binding.tvVisitStatusBadge.text = statusText
            binding.tvVisitStatusBadge.background = badgeDrawable
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<VisitEntity>() {
        override fun areItemsTheSame(oldItem: VisitEntity, newItem: VisitEntity): Boolean {
            return oldItem.localId == newItem.localId
        }

        override fun areContentsTheSame(oldItem: VisitEntity, newItem: VisitEntity): Boolean {
            return oldItem == newItem
        }
    }
}
