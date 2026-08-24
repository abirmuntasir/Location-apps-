package com.example.locationsir

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.locationsir.ViewModel.AuthViewModel
import com.example.locationsir.databinding.ActivityMyProfileBinding

import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MyProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyProfileBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Read intent extras passed from FriendListActivity
        val userId = intent.getStringExtra("USER_ID") ?: ""
        val username = intent.getStringExtra("USERNAME") ?: ""
        val email = intent.getStringExtra("EMAIL") ?: ""
        val lat = intent.getDoubleExtra("LATITUDE", 0.0)
        val long = intent.getDoubleExtra("LONGITUDE", 0.0)

        // Populate Views
        binding.tvProfileUserId.text = userId
        binding.etProfileUsername.setText(username)
        binding.tvProfileEmail.text = email

        binding.tvProfileLatitude.text = if (lat != 0.0) "Lat: $lat" else "Lat: --"
        binding.tvProfileLongitude.text = if (long != 0.0) "Long: $long" else "Long: --"

        binding.btnUpdateProfile.setOnClickListener {
            val newUsername = binding.etProfileUsername.text.toString().trim()
            viewModel.updateUsername(newUsername)
        }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.updateUsernameState.collectLatest { state ->
                    when (state) {
                        is UiState.Idle -> {}
                        is UiState.Loading -> {
                            binding.btnUpdateProfile.isEnabled = false
                        }

                        is UiState.Success -> {
                            binding.btnUpdateProfile.isEnabled = true
                            Toast.makeText(
                                this@MyProfileActivity,
                                "Username updated!",
                                Toast.LENGTH_SHORT
                            ).show()

                            // Intent back to FriendListActivity
                            val intent =
                                Intent(this@MyProfileActivity, FriendListActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            startActivity(intent)
                            finish()
                        }

                        is UiState.Error -> {
                            binding.btnUpdateProfile.isEnabled = true
                            Toast.makeText(
                                this@MyProfileActivity,
                                state.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }
}