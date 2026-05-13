package com.attenance.app.view.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.attenance.app.databinding.RowNotificationBinding
import com.attenance.app.view.model.NotificationModel
import java.text.SimpleDateFormat
import java.util.*

class NotificationAdapter(private var list: List<NotificationModel>) :
    RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    inner class NotificationViewHolder(val binding: RowNotificationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = RowNotificationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val item = list[position]

        holder.binding.tvMessage.text = item.message
        holder.binding.tvSender.text = "- Sent by ${item.sender}"

        // மில்லிசெகண்ட்ஸ் நேரத்தை "dd MMM, hh:mm a" வடிவத்திற்கு மாற்றுதல்
        if (item.timestamp != 0L) {
            val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
            val date = Date(item.timestamp)
            holder.binding.tvTime.text = sdf.format(date)
        }
    }

    override fun getItemCount(): Int = list.size

    // டேட்டா அப்டேட் செய்ய
    fun updateData(newList: List<NotificationModel>) {
        this.list = newList
        notifyDataSetChanged()
    }
}