package com.example.project_hm

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProviderAdapter(
    private val providers: List<ProviderModel>,
    private val onBookClick: (ProviderModel) -> Unit
) : RecyclerView.Adapter<ProviderAdapter.ProviderViewHolder>() {

    inner class ProviderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvService: TextView = view.findViewById(R.id.tvService)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val btnBook: Button = view.findViewById(R.id.btnBook)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProviderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_provider, parent, false)
        return ProviderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProviderViewHolder, position: Int) {
        val provider = providers[position]
        holder.tvName.text = provider.name ?: "Unknown"
        holder.tvService.text = provider.service ?: "General Service"
        holder.tvPrice.text = "Rs. ${provider.price ?: "0"}"
        holder.btnBook.setOnClickListener { onBookClick(provider) }
    }

    override fun getItemCount() = providers.size
}