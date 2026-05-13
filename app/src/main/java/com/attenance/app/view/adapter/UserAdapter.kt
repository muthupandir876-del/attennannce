package com.attenance.app.view.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.attenance.app.databinding.RowUserBinding
import com.attenance.app.view.model.UserModel

class UserAdapter(private val onClick: (UserModel) -> Unit) :
    RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    private var userList = listOf<UserModel>()

    fun submitList(list: List<UserModel>) {
        userList = list
        notifyDataSetChanged()
    }

    inner class UserViewHolder(private val binding: RowUserBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(user: UserModel) {
            binding.tvUserName.text = user.name
            binding.tvUserEmail.text = user.email

            binding.root.setOnClickListener {
                onClick(user)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = RowUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(userList[position])
    }

    override fun getItemCount() = userList.size
}