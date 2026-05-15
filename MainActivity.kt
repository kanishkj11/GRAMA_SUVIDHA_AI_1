package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivityMainBinding
import com.example.aipoweredgrama_suvidhasmartvillageassistance.fragments.AnnouncementsFragment
import com.example.aipoweredgrama_suvidhasmartvillageassistance.fragments.HistoryFragment
import com.example.aipoweredgrama_suvidhasmartvillageassistance.fragments.HomeFragment
import com.example.aipoweredgrama_suvidhasmartvillageassistance.fragments.ProfileFragment
import com.example.aipoweredgrama_suvidhasmartvillageassistance.models.Announcement
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()

        setSupportActionBar(binding.toolbar)

        // Set default fragment
        loadFragment(HomeFragment())

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> loadFragment(HomeFragment())
                R.id.nav_history -> loadFragment(HistoryFragment())
                R.id.nav_announcements -> loadFragment(AnnouncementsFragment())
                R.id.nav_profile -> loadFragment(ProfileFragment())
            }
            true
        }

        setupAnnouncementListener()
    }

    private fun setupAnnouncementListener() {
        db.collection("announcements")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener
                
                if (snapshots != null && !snapshots.isEmpty) {
                    val announcement = snapshots.documents[0].toObject(Announcement::class.java)
                    announcement?.let {
                        val prefs = getSharedPreferences("Announcements", MODE_PRIVATE)
                        val lastSeenId = prefs.getString("last_seen_id", "")
                        
                        if (it.id != lastSeenId) {
                            showAnnouncementPopup(it)
                            prefs.edit().putString("last_seen_id", it.id).apply()
                        }
                    }
                }
            }
    }

    private fun showAnnouncementPopup(announcement: Announcement) {
        AlertDialog.Builder(this)
            .setTitle("New Announcement: " + announcement.title)
            .setMessage(announcement.message + "\n\n- From: " + announcement.department)
            .setPositiveButton("View All") { _, _ ->
                binding.bottomNavigation.selectedItemId = R.id.nav_announcements
            }
            .setNegativeButton("Dismiss", null)
            .setIcon(android.R.drawable.ic_dialog_info)
            .show()
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }

    fun selectBottomNavItem(itemId: Int) {
        binding.bottomNavigation.selectedItemId = itemId
    }
}
