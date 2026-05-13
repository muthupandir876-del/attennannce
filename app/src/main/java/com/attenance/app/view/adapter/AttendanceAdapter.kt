package com.attenance.app.view.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.attenance.app.R
import com.attenance.app.databinding.ItemAttendanceBinding
import com.attenance.app.view.model.AttendanceModel
import com.bumptech.glide.Glide

class AttendanceAdapter :
    ListAdapter<AttendanceModel, AttendanceAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemAttendanceBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: AttendanceModel) {
            binding.tvDate.text     = "📅 ${item.date}"
            binding.tvLocation.text = "${item.address} "
            binding.tvNote.text     = if (item.note.isNotEmpty()) "📝 ${item.note}" else ""

            if (item.imageUrl.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(binding.ivPhoto)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAttendanceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<AttendanceModel>() {
        override fun areItemsTheSame(old: AttendanceModel, new: AttendanceModel) = old.date == new.date
        override fun areContentsTheSame(old: AttendanceModel, new: AttendanceModel) = old == new
    }
}