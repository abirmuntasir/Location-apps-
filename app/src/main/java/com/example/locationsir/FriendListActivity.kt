package com.example.locationsir

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.locationsir.Adapter.FriendAdapter
import com.example.locationsir.Model.AppUsers
import com.example.locationsir.ViewModel.AuthViewModel
import com.example.locationsir.databinding.ActivityFriendListBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FriendListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFriendListBinding
    private val viewModel: AuthViewModel by viewModels()
    private val adapter = FriendAdapter { selectedUser ->
        val intent = Intent(this, MapsActivity::class.java).apply {
            putExtra("SINGLE_USER", selectedUser)
        }
        startActivity(intent)
    }
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Location Permission Request Launcher
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false)
        val coarseLocationGranted = permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false)

        if (fineLocationGranted || coarseLocationGranted) {
            fetchDeviceLocation()
        } else {
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFriendListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupRecyclerView()
        setupDrawer()
        loadNavHeaderGreeting()
        observeState()
        checkLocationPermission()

        viewModel.fetchUsers()



        binding.btnAllLocations.setOnClickListener {
            val currentUid = FirebaseAuth.getInstance().currentUser?.uid
            FirebaseFirestore.getInstance().collection("users").get()
                .addOnSuccessListener { snapshot ->
                    val allUsers = snapshot.toObjects(AppUsers::class.java)
                    val intent = Intent(this, MapsActivity::class.java).apply {
                        putExtra("USERS_LIST", ArrayList(allUsers))
                    }
                    startActivity(intent)
                }
        }
    }

    private fun setupRecyclerView() {
        binding.rvFriendList.apply {
            layoutManager = LinearLayoutManager(this@FriendListActivity)
            adapter = this@FriendListActivity.adapter
        }
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                fetchDeviceLocation()
            }
            else -> {
                locationPermissionRequest.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchDeviceLocation() {
        val cancellationTokenSource = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                viewModel.updateLocation(location.latitude, location.longitude)
            } else {
                Toast.makeText(this, "Unable to capture location state", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Location error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.usersListState.collectLatest { state ->
                        when (state) {
                            is UiState.Idle -> { }
                            is UiState.Loading -> { }
                            is UiState.Success -> {
                                adapter.updateUsers(state.data)
                            }
                            is UiState.Error -> {
                                Toast.makeText(this@FriendListActivity, state.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                launch {
                    viewModel.locationUpdateState.collectLatest { state ->
                        when (state) {
                            is UiState.Success -> {
                                Toast.makeText(this@FriendListActivity, "Location updated successfully!", Toast.LENGTH_SHORT).show()
                            }
                            is UiState.Error -> {
                                Toast.makeText(this@FriendListActivity, state.message, Toast.LENGTH_SHORT).show()
                            }
                            else -> { }
                        }
                    }
                }
            }
        }
    }
    private fun setupDrawer() {
        // Open drawer on button click
        binding.btnOpenDrawer.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        // Handle drawer items click
        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            binding.drawerLayout.closeDrawer(GravityCompat.START)

            when (menuItem.itemId) {
                R.id.nav_profile -> {
                    openMyProfile()
                    true
                }
                R.id.nav_logout -> {
                    viewModel.logout()
                    val intent = Intent(this, SignInActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadNavHeaderGreeting() {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val headerView = binding.navigationView.getHeaderView(0)
        val tvGreeting = headerView.findViewById<TextView>(R.id.tvNavHeaderGreeting)

        FirebaseFirestore.getInstance().collection("users").document(currentUid).get()
            .addOnSuccessListener { document ->
                val username = document.getString("username") ?: "User"
                tvGreeting.text = "Hello, $username"
            }
    }

    private fun openMyProfile() {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(currentUid).get()
            .addOnSuccessListener { document ->
                val currentUser = document.toObject(AppUsers::class.java)
                currentUser?.let { user ->
                    val intent = Intent(this, MyProfileActivity::class.java).apply {
                        putExtra("USER_ID", user.userId)
                        putExtra("USERNAME", user.username)
                        putExtra("EMAIL", user.email)
                        putExtra("LATITUDE", user.latitude ?: 0.0)
                        putExtra("LONGITUDE", user.longitude ?: 0.0)
                    }
                    startActivity(intent)
                }
            }
    }


}
