package com.example.project_hm

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ReviewsActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var toolbar: Toolbar
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoReviews: TextView

    private val reviewsList = mutableListOf<Review>()
    private lateinit var adapter: ReviewAdapter

    data class Review(
        val id: String = "",
        val customerName: String = "",
        val rating: Float = 0f,
        val comment: String = "",
        val timestamp: Long = System.currentTimeMillis()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reviews)

        database = FirebaseDatabase.getInstance().getReference("Reviews")

        initViews()
        setupToolbar()
        setupRecyclerView()
        loadReviews()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvNoReviews = findViewById(R.id.tvNoReviews)
    }

    private fun setupToolbar() {
        toolbar.setNavigationIcon(R.drawable.ic_arrow_left)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ReviewAdapter(reviewsList)
        recyclerView.adapter = adapter
    }

    private fun loadReviews() {
        val providerId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        showProgress(true)

        database.orderByChild("providerId").equalTo(providerId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    reviewsList.clear()
                    for (reviewSnapshot in snapshot.children) {
                        val review = Review(
                            id = reviewSnapshot.key ?: "",
                            customerName = reviewSnapshot.child("customerName").value?.toString() ?: "Customer",
                            rating = reviewSnapshot.child("rating").value?.toString()?.toFloatOrNull() ?: 0f,
                            comment = reviewSnapshot.child("comment").value?.toString() ?: "",
                            timestamp = reviewSnapshot.child("timestamp").value?.toString()?.toLongOrNull() ?: System.currentTimeMillis()
                        )
                        reviewsList.add(review)
                    }

                    showProgress(false)

                    if (reviewsList.isEmpty()) {
                        tvNoReviews.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvNoReviews.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                        adapter.notifyDataSetChanged()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    showProgress(false)
                    Toast.makeText(this@ReviewsActivity, "Error loading reviews", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    inner class ReviewAdapter(
        private val reviews: List<Review>
    ) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ReviewViewHolder {
            val view = layoutInflater.inflate(R.layout.item_review, parent, false)
            return ReviewViewHolder(view)
        }

        override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
            holder.bind(reviews[position])
        }

        override fun getItemCount() = reviews.size

        inner class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvCustomerName: TextView = itemView.findViewById(R.id.tvCustomerName)
            private val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
            private val tvComment: TextView = itemView.findViewById(R.id.tvComment)
            private val tvDate: TextView = itemView.findViewById(R.id.tvDate)

            fun bind(review: Review) {
                tvCustomerName.text = review.customerName
                ratingBar.rating = review.rating
                tvComment.text = review.comment
                tvDate.text = android.text.format.DateFormat.format("dd MMM yyyy", review.timestamp)
            }
        }
    }
}