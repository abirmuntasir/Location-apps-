package com.example.locationsir.Adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.locationsir.Model.AppUsers
import com.example.locationsir.databinding.ItemUserBinding


class FriendAdapter(
    private var users: List<AppUsers> = emptyList(),
    private val onItemClick: (AppUsers) -> Unit
) : RecyclerView.Adapter<FriendAdapter.FriendViewHolder>() {

    inner class FriendViewHolder(val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FriendViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FriendViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FriendViewHolder, position: Int) {
        val user = users[position]
        with(holder.binding) {
            tvUsername.text = user.username.ifEmpty { "No Username" }
            tvEmail.text = user.email.ifEmpty { "No Email" }
            tvLatitude.text = if (user.latitude != null) "Lat: ${user.latitude}" else "Lat: --"
            tvLongitude.text = if (user.longitude != null) "Long: ${user.longitude}" else "Long: --"

            root.setOnClickListener {
                onItemClick(user)
            }
        }
    }

    override fun getItemCount(): Int = users.size

    fun updateUsers(newUsers: List<AppUsers>) {
        this.users = newUsers
        notifyDataSetChanged()
    }
}