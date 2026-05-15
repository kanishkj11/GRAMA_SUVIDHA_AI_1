package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivityRoleSelectionBinding
import com.example.aipoweredgrama_suvidhasmartvillageassistance.utils.LocaleHelper

class RoleSelectionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRoleSelectionBinding

    override fun attachBaseContext(newBase: android.content.Context) {
        val lang = LocaleHelper.getLanguage(newBase) ?: "en"
        super.attachBaseContext(LocaleHelper.setLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityRoleSelectionBinding.inflate(layoutInflater)
            setContentView(binding.root)

            binding.btnLanguage.setOnClickListener {
                showLanguageDialog()
            }

            binding.cardCitizen.setOnClickListener {
                Log.d("RoleSelection", "Citizen clicked")
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
            }

            binding.cardDepartment.setOnClickListener {
                Log.d("RoleSelection", "Department clicked")
                val intent = Intent(this, DepartmentLoginActivity::class.java)
                startActivity(intent)
            }
        } catch (e: Exception) {
            Log.e("RoleSelection", "Inflation error: ${e.message}")
            Toast.makeText(this, "UI Error", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("English", "ಕನ್ನಡ (Kannada)", "हिंदी (Hindi)")
        val codes = arrayOf("en", "kn", "hi")
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.select_language)
            .setItems(languages) { _, which ->
                LocaleHelper.setLocale(this, codes[which])
                recreate() // Restart activity to apply changes
            }
            .show()
    }
}
