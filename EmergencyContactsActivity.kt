package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aipoweredgrama_suvidhasmartvillageassistance.adapters.EmergencyAdapter
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivityEmergencyContactsBinding
import com.example.aipoweredgrama_suvidhasmartvillageassistance.models.EmergencyContact

class EmergencyContactsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEmergencyContactsBinding

    private val contacts = listOf(
        EmergencyContact("Police", "100"),
        EmergencyContact("Ambulance", "102"),
        EmergencyContact("Fire Station", "101"),
        EmergencyContact("Panchayat Office", "080-12345678")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmergencyContactsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { 
            finish()
        }

        binding.rvEmergency.layoutManager = LinearLayoutManager(this)
        binding.rvEmergency.adapter = EmergencyAdapter(contacts) { contact ->
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:${contact.number}")
            startActivity(intent)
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
