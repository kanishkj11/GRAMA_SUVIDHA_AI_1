package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivityDepartmentRegisterBinding
import com.example.aipoweredgrama_suvidhasmartvillageassistance.models.DepartmentUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DepartmentRegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDepartmentRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private val departments = arrayOf(
        "Road Department",
        "Water Department",
        "Electricity Department",
        "Sanitation Department",
        "Street Light Department",
        "Drainage Department"
    )

    private var isOtpSent = false
    private val mockOtp = "123456"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDepartmentRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { 
            finish()
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, departments)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDepartment.adapter = adapter

        binding.btnSendOtp.setOnClickListener {
            val phone = binding.etPhone.text.toString().trim()
            if (phone.length < 10) {
                Toast.makeText(this, "Enter valid phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            checkPhoneUniqueness(phone)
        }

        binding.btnRegister.setOnClickListener {
            registerDepartmentStaff()
        }
    }

    private fun checkPhoneUniqueness(phone: String) {
        binding.btnSendOtp.isEnabled = false
        // Check department users
        db.collection("department_users")
            .whereEqualTo("phoneNumber", phone)
            .get()
            .addOnSuccessListener { deptResult ->
                if (!deptResult.isEmpty) {
                    Toast.makeText(this, "This phone number is already registered as staff!", Toast.LENGTH_LONG).show()
                    binding.btnSendOtp.isEnabled = true
                } else {
                    // Also check regular users
                    db.collection("users")
                        .whereEqualTo("phoneNumber", phone)
                        .get()
                        .addOnSuccessListener { result ->
                            if (!result.isEmpty) {
                                Toast.makeText(this, "This phone number is already registered as citizen!", Toast.LENGTH_LONG).show()
                                binding.btnSendOtp.isEnabled = true
                            } else {
                                sendOtp()
                            }
                        }
                }
            }
            .addOnFailureListener {
                binding.btnSendOtp.isEnabled = true
                Toast.makeText(this, "Error checking uniqueness", Toast.LENGTH_SHORT).show()
            }
    }

    private fun sendOtp() {
        isOtpSent = true
        binding.layoutOtp.visibility = View.VISIBLE
        binding.btnSendOtp.text = "OTP Sent (Demo: 123456)"
        Toast.makeText(this, "OTP Sent! For demo, use 123456", Toast.LENGTH_LONG).show()
    }

    private fun registerDepartmentStaff() {
        val name = binding.etStaffName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val department = binding.spinnerDepartment.selectedItem.toString()
        val enteredOtp = binding.etOtp.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isOtpSent) {
            Toast.makeText(this, "Please verify your phone number first", Toast.LENGTH_SHORT).show()
            return
        }

        if (enteredOtp != mockOtp) {
            Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid ?: ""
                    val deptUser = DepartmentUser(uid, department, email, "department", phone, name)
                    
                    db.collection("department_users").document(uid).set(deptUser)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Department Staff Registered", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, DepartmentDashboardActivity::class.java)
                            intent.putExtra("DEPARTMENT", department)
                            startActivity(intent)
                            finish()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Firestore Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Auth Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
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
