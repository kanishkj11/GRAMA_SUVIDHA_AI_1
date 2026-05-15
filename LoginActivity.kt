package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aipoweredgrama_suvidhasmartvillageassistance.adapters.ProblemSliderAdapter
import com.example.aipoweredgrama_suvidhasmartvillageassistance.adapters.VillageProblem
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    private val sliderHandler = Handler(Looper.getMainLooper())

    private val problems = listOf(
        VillageProblem("Road potholes near Ramohalli Main Road", "Your complaint can improve your village."),
        VillageProblem("Garbage dumping in Anchepalya streets", "Together we can build a cleaner Grama."),
        VillageProblem("Water leakage near Kumbalgodu bus stand", "Digital solutions for local problems."),
        VillageProblem("Street lights not working in village roads", "Together we can build a safer Grama."),
        VillageProblem("Drainage blockage during rainy season", "Improve your village infrastructure."),
        VillageProblem("Electricity issues in rural areas", "Report problems instantly."),
        VillageProblem("Waste collection delays", "Clean Grama, Green Grama."),
        VillageProblem("Broken public taps", "Save water, save village."),
        VillageProblem("Illegal dumping near roadside areas", "Be a responsible citizen."),
        VillageProblem("Poor road maintenance in internal streets", "Digital governance for everyone.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar for back arrow
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { 
            finish()
        }

        auth = FirebaseAuth.getInstance()

        setupSlider()

        binding.btnLogin.setOnClickListener {
            loginCitizen()
        }

        binding.tvCreateAccount.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginCitizen() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun setupSlider() {
        try {
            val adapter = ProblemSliderAdapter(problems)
            binding.viewPagerProblems.adapter = adapter

            val runnable = object : Runnable {
                override fun run() {
                    if (problems.isNotEmpty()) {
                        var currentItem = binding.viewPagerProblems.currentItem
                        currentItem = (currentItem + 1) % problems.size
                        binding.viewPagerProblems.currentItem = currentItem
                        sliderHandler.postDelayed(this, 3000)
                    }
                }
            }
            sliderHandler.postDelayed(runnable, 3000)
        } catch (e: Exception) {
            Log.e("LoginActivity", "Slider error: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        sliderHandler.removeCallbacksAndMessages(null)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
