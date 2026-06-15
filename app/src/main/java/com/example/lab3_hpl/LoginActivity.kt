package com.example.lab3_hpl

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lab3_hpl.databinding.ActivityLoginBinding
import com.example.lab3_hpl.repository.TaskRepository

/**
 * Level 3 – login screen.
 *
 * Demo credentials:
 *   admin@example.com / admin123  → ADMIN role (sees & edits all tasks)
 *   user@example.com  / user123   → USER  role (sees own tasks only)
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var repo: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = TaskRepository.getInstance(this)

        // If already logged in – skip straight to main
        if (repo.currentUser != null) {
            openMain()
            return
        }

        with(binding) {
            loginButton.setOnClickListener {
                val email    = emailEditText.text.toString().trim()
                val password = passwordEditText.text.toString()

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(
                        this@LoginActivity,
                        getString(R.string.error_empty_fields), Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val user = repo.login(email, password)
                if (user != null) {
                    Toast.makeText(
                        this@LoginActivity,
                        "${getString(R.string.welcome)}, ${user.name}!", Toast.LENGTH_SHORT
                    ).show()
                    openMain()
                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        getString(R.string.error_wrong_credentials), Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
