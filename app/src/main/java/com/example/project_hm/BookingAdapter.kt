package com.example.project_hm

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BookingAdapter(
    private var bookings: List<Booking>,
    private val isProviderSide: Boolean = true,
    private val onAction: (Booking, String) -> Unit = { _, _ -> }
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    fun updateList(newList: List<Booking>) {
        bookings = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        holder.bind(bookings[position])
    }

    override fun getItemCount() = bookings.size

    inner class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvServiceName: TextView = itemView.findViewById(R.id.tvServiceName)
        private val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        private val tvDateTime: TextView = itemView.findViewById(R.id.tvDateTime)
        private val tvAddress: TextView = itemView.findViewById(R.id.tvAddress)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val actionButtons: LinearLayout = itemView.findViewById(R.id.actionButtons)
        private val actionButtonsInProgress: LinearLayout = itemView.findViewById(R.id.actionButtonsInProgress)
        private val btnAccept: Button = itemView.findViewById(R.id.btnAccept)
        private val btnReject: Button = itemView.findViewById(R.id.btnReject)
        private val btnStart: Button = itemView.findViewById(R.id.btnStart)
        private val btnComplete: Button = itemView.findViewById(R.id.btnComplete)
        private val btnCancel: Button = itemView.findViewById(R.id.btnCancel)

        fun bind(booking: Booking) {
            tvServiceName.text = booking.service
            tvUserName.text = if (isProviderSide) {
                "Customer: ${booking.username}"
            } else {
                "Provider: ${booking.providerName}"
            }
            tvDateTime.text = "${booking.date} at ${booking.timeSlot}"
            tvAddress.text = booking.address
            tvAmount.text = "₹${booking.price}"

            // Reset visibilities
            actionButtons.visibility = View.GONE
            actionButtonsInProgress.visibility = View.GONE
            btnCancel.visibility = View.GONE

            // Set status color and button visibility
            when (booking.status.lowercase()) {
                "pending" -> {
                    tvStatus.text = "Pending"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                    if (isProviderSide) {
                        actionButtons.visibility = View.VISIBLE
                    } else {
                        btnCancel.visibility = View.VISIBLE
                    }
                }
                "accepted" -> {
                    tvStatus.text = "Accepted"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#2196F3"))
                    if (isProviderSide) {
                        actionButtonsInProgress.visibility = View.VISIBLE
                    }
                }
                "in_progress" -> {
                    tvStatus.text = "In Progress"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                    if (isProviderSide) {
                        actionButtonsInProgress.visibility = View.VISIBLE
                        btnStart.visibility = View.GONE // Hide start button as it is already started
                    }
                }
                "completed" -> {
                    tvStatus.text = "Completed"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                }
                "cancelled" -> {
                    tvStatus.text = "Cancelled"
                    tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
                }
            }

            btnAccept.setOnClickListener { onAction(booking, "accept") }
            btnReject.setOnClickListener { onAction(booking, "reject") }
            btnStart.setOnClickListener { onAction(booking, "start") }
            btnComplete.setOnClickListener { onAction(booking, "complete") }
            btnCancel.setOnClickListener { onAction(booking, "cancel") }
        }
    }
}