package com.attenance.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.attenance.app.databinding.ItemAdminattendanceBinding
import com.attenance.app.model.AttendanceRecord
import com.bumptech.glide.Glide

class AttendanceListAdapter(
    private val items: List<AttendanceRecord>,
    private val onItemClick: (AttendanceRecord) -> Unit
) : RecyclerView.Adapter<AttendanceListAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemAdminattendanceBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AttendanceRecord) {
            binding.apply {
                tvDate.text = item.date
                tvAddress.text = "📍 ${item.address}"
                tvNote.text = if (item.note.isNotEmpty()) "📝 ${item.note}" else "No notes"
                
                // Set status with color
                when (item.status) {
                    "PRESENT" -> {
                        tvStatus.text = "✓ Present"
                        tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                        viewStatusIndicator.setBackgroundColor(
                            android.graphics.Color.parseColor("#4CAF50")
                        )
                    }
                    "ABSENT" -> {
                        tvStatus.text = "✕ Absent"
                        tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
                        viewStatusIndicator.setBackgroundColor(
                            android.graphics.Color.parseColor("#F44336")
                        )
                    }
                    "LEAVE" -> {
                        tvStatus.text = "📋 Leave"
                        tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                        viewStatusIndicator.setBackgroundColor(
                            android.graphics.Color.parseColor("#FF9800")
                        )
                    }
                }

                // Load image
                if (item.imageUrl.isNotEmpty()) {
                    Glide.with(ivAttendanceImage.context)
                        .load(item.imageUrl)
                        .centerCrop()
                        .into(ivAttendanceImage)
                }

                root.setOnClickListener {
                    onItemClick(item)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminattendanceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size
}
