package com.example.project_hm

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ServiceAdapter(
    private val onItemClick: (Service) -> Unit
) : RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder>() {

    private var services = listOf<Service>()

    fun submitList(newList: List<Service>) {
        services = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_service_card, parent, false)
        return ServiceViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(services[position])
    }

    override fun getItemCount() = services.size

    inner class ServiceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        private val tvServiceName: TextView = itemView.findViewById(R.id.tvServiceName)
        private val tvProviderName: TextView = itemView.findViewById(R.id.tvProviderName)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
        private val btnBook: Button = itemView.findViewById(R.id.btnBook)

        fun bind(service: Service) {
            tvCategory.text = service.category
            tvServiceName.text = service.serviceName 
            tvProviderName.text = service.providerName.ifEmpty { "Service Provider" }
            tvPrice.text = service.getFormattedPrice()
            
            // Fixed: Check if duration already contains "hour" to prevent "2 hours hours"
            val durationText = service.duration.lowercase()
            if (durationText.contains("hour")) {
                tvDuration.text = service.duration
            } else {
                tvDuration.text = "${service.duration} hours"
            }

            btnBook.setOnClickListener {
                onItemClick(service)
            }
        }
    }
}