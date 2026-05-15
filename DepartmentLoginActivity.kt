package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivityDepartmentLoginBinding
import com.google.firebase.auth.FirebaseAuth

class DepartmentLoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDepartmentLoginBinding
    private lateinit var auth: FirebaseAuth

    private val departments = arrayOf(
        "Road Department",
        "Water Department",
        "Electricity Department",
        "Sanitation Department",
        "Street Light Department",
        "Drainage Department"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDepartmentLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar for back arrow
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { 
            finish()
        }

        auth = FirebaseAuth.getInstance()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, departments)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDepartment.adapter = adapter

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val department = binding.spinnerDepartment.selectedItem.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        // In a real app, we would verify the user's role and department from Firestore here
                        val intent = Intent(this, DepartmentDashboardActivity::class.java)
                        intent.putExtra("DEPARTMENT", department)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Login Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        binding.tvCreateDeptAccount.setOnClickListener {
            startActivity(Intent(this, DepartmentRegisterActivity::class.java))
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
