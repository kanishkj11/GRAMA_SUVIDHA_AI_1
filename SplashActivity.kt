package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivitySplashBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load and start animation
        val anim = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        binding.logo.startAnimation(anim)
        binding.tvAppName.startAnimation(anim)
        binding.tvWelcome.startAnimation(anim)

        Handler(Looper.getMainLooper()).postDelayed({
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                checkUserRole(currentUser.uid)
            } else {
                startActivity(Intent(this, RoleSelectionActivity::class.java))
                finish()
            }
        }, 3500) // Slightly longer to allow animation to play
    }

    private fun checkUserRole(uid: String) {
        val db = FirebaseFirestore.getInstance()
        
        // Try to find user in citizens collection
        db.collection("users").document(uid).get().addOnSuccessListener { document ->
            if (document.exists()) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                // Try to find in department_users collection
                db.collection("department_users").document(uid).get().addOnSuccessListener { deptDoc ->
                    if (deptDoc.exists()) {
                        val dept = deptDoc.getString("department") ?: ""
                        val intent = Intent(this, DepartmentDashboardActivity::class.java)
                        intent.putExtra("DEPARTMENT", dept)
                        startActivity(intent)
                        finish()
                    } else {
                        // Unknown user, go to role selection
                        startActivity(Intent(this, RoleSelectionActivity::class.java))
                        finish()
                    }
                }.addOnFailureListener {
                    startActivity(Intent(this, RoleSelectionActivity::class.java))
                    finish()
                }
            }
        }.addOnFailureListener {
            startActivity(Intent(this, RoleSelectionActivity::class.java))
            finish()
        }
    }
}
