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

class MyServicesActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var toolbar: Toolbar
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoServices: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddNew: Button

    private val servicesList = mutableListOf<ServiceItem>()
    private lateinit var adapter: ServiceAdapter

    data class ServiceItem(
        val id: String = "",
        val name: String = "",
        val category: String = "",
        val price: Double = 0.0,
        val duration: String = ""
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_services)

        database = FirebaseDatabase.getInstance().getReference("Services")

        initViews()
        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        loadServices()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        progressBar = findViewById(R.id.progressBar)
        tvNoServices = findViewById(R.id.tvNoServices)
        recyclerView = findViewById(R.id.recyclerView)
        btnAddNew = findViewById(R.id.btnAddNew)
    }

    private fun setupToolbar() {
        toolbar.setNavigationIcon(R.drawable.ic_arrow_left)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ServiceAdapter(servicesList) { service ->
            deleteService(service)
        }
        recyclerView.adapter = adapter
    }

    private fun setupClickListeners() {
        btnAddNew.setOnClickListener {
            startActivity(android.content.Intent(this, ManageServicesActivity::class.java))
            finish()
        }
    }

    private fun loadServices() {
        val providerId = FirebaseAuth.getInstance().currentUser?.uid
        if (providerId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        showProgress(true)

        database.orderByChild("providerId").equalTo(providerId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    servicesList.clear()

                    for (serviceSnapshot in snapshot.children) {
                        val service = ServiceItem(
                            id = serviceSnapshot.key ?: "",
                            name = serviceSnapshot.child("name").value?.toString() ?: "",
                            category = serviceSnapshot.child("category").value?.toString() ?: "",
                            price = serviceSnapshot.child("price").value?.toString()?.toDoubleOrNull() ?: 0.0,
                            duration = serviceSnapshot.child("duration").value?.toString() ?: ""
                        )
                        servicesList.add(service)
                    }

                    showProgress(false)

                    if (servicesList.isEmpty()) {
                        tvNoServices.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvNoServices.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                        adapter.notifyDataSetChanged()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    showProgress(false)
                    Toast.makeText(this@MyServicesActivity,
                        "Error loading services: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun deleteService(service: ServiceItem) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Service")
            .setMessage("Are you sure you want to delete '${service.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                showProgress(true)
                database.child(service.id).removeValue()
                    .addOnSuccessListener {
                        showProgress(false)
                        Toast.makeText(this, "Service deleted", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        showProgress(false)
                        Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            recyclerView.visibility = View.GONE
        }
    }

    inner class ServiceAdapter(
        private val services: List<ServiceItem>,
        private val onDelete: (ServiceItem) -> Unit
    ) : RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder>() {

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ServiceViewHolder {
            val view = layoutInflater.inflate(R.layout.item_my_service, parent, false)
            return ServiceViewHolder(view)
        }

        override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
            holder.bind(services[position])
        }

        override fun getItemCount() = services.size

        inner class ServiceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvServiceName: TextView = itemView.findViewById(R.id.tvServiceName)
            private val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
            private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
            private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
            private val btnDelete: Button = itemView.findViewById(R.id.btnDelete)

            fun bind(service: ServiceItem) {
                tvServiceName.text = service.name
                tvCategory.text = service.category
                tvPrice.text = "₹${service.price}"
                tvDuration.text = service.duration
                btnDelete.setOnClickListener { onDelete(service) }
            }
        }
    }
}