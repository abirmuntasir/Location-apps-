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
import com.example.locationsir.databinding.ActivitySignUpBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignUpBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignUp.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            viewModel.signUp(email, pass, username)
        }

        binding.tvGoToSignIn.setOnClickListener {
            finish()
        }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.signUpState.collectLatest { state ->
                    when (state) {
                        is UiState.Idle -> { }
                        is UiState.Loading -> {
                            binding.btnSignUp.isEnabled = false
                        }
                        is UiState.Success -> {
                            binding.btnSignUp.isEnabled = true
                            state.data?.let {
                                Toast.makeText(this@SignUpActivity, "Account Created!", Toast.LENGTH_SHORT).show()
                                val intent =
                                    Intent(this@SignUpActivity, FriendListActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                finish()
                            }
                        }
                        is UiState.Error -> {
                            binding.btnSignUp.isEnabled = true
                            Toast.makeText(this@SignUpActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}