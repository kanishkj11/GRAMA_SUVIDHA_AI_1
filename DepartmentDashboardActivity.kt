package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aipoweredgrama_suvidhasmartvillageassistance.adapters.DepartmentComplaintAdapter
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivityDepartmentDashboardBinding
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.DialogAnnouncementBinding
import com.example.aipoweredgrama_suvidhasmartvillageassistance.models.Complaint
import com.example.aipoweredgrama_suvidhasmartvillageassistance.models.Announcement
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class DepartmentDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDepartmentDashboardBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var storage: FirebaseStorage
    
    private var departmentName: String = ""
    private var complaintToUpdate: Complaint? = null
    private var uploadField: String = ""

    private val pickResolvedImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val imageUri = result.data?.data
            if (imageUri != null && complaintToUpdate != null) {
                uploadImage(complaintToUpdate!!.complaintId, imageUri, uploadField)
            }
        }
    }

    private val pickResolvedVideoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val videoUri = result.data?.data
            if (videoUri != null && complaintToUpdate != null) {
                uploadVideo(complaintToUpdate!!.complaintId, videoUri, uploadField)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDepartmentDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        storage = FirebaseStorage.getInstance()
        
        departmentName = intent.getStringExtra("DEPARTMENT") ?: "Department"
        
        // Setup Toolbar with Back Arrow acting as Logout
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = departmentName
        binding.toolbar.setNavigationOnClickListener {
            logoutUser()
        }

        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == R.id.action_logout) {
                logoutUser()
                true
            } else false
        }

        binding.fabAnnouncement.setOnClickListener {
            showAnnouncementDialog()
        }

        binding.etSearchComplaints.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterComplaints(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.rvDeptComplaints.layoutManager = LinearLayoutManager(this)
        fetchComplaints()
    }

    private var allComplaintsList = listOf<Complaint>()

    private fun filterComplaints(query: String) {
        val filtered = if (query.isEmpty()) {
            allComplaintsList
        } else {
            allComplaintsList.filter { 
                it.title.contains(query, ignoreCase = true) || 
                it.streetName.contains(query, ignoreCase = true) ||
                it.wardNumber.contains(query, ignoreCase = true) ||
                it.complaintId.contains(query, ignoreCase = true)
            }
        }
        updateUI(filtered, false)
    }

    private fun showAnnouncementDialog() {
        val dialogBinding = DialogAnnouncementBinding.inflate(layoutInflater)
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Post") { _, _ ->
                val title = dialogBinding.etAnnouncementTitle.text.toString().trim()
                val message = dialogBinding.etAnnouncementMessage.text.toString().trim()
                if (title.isNotEmpty() && message.isNotEmpty()) {
                    postAnnouncement(title, message)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun postAnnouncement(title: String, message: String) {
        val id = UUID.randomUUID().toString()
        val announcement = Announcement(
            id, title, message, departmentName, Timestamp.now()
        )
        db.collection("announcements").document(id).set(announcement)
            .addOnSuccessListener {
                Toast.makeText(this, "Announcement Posted", Toast.LENGTH_SHORT).show()
            }
    }

    private fun fetchComplaints() {
        db.collection("complaints")
            .whereEqualTo("assignedDepartment", departmentName)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Query Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val complaints = value?.toObjects(Complaint::class.java) ?: emptyList()
                allComplaintsList = complaints.sortedWith(compareByDescending<Complaint> { 
                    when(it.priority) {
                        "High" -> 3
                        "Medium" -> 2
                        "Low" -> 1
                        else -> 0
                    }
                }.thenByDescending { it.timestamp })
                
                checkDeadlines(allComplaintsList)
                filterComplaints(binding.etSearchComplaints.text.toString())
            }
    }

    private fun checkDeadlines(complaints: List<Complaint>) {
        val now = Timestamp.now()
        complaints.forEach { complaint ->
            if (complaint.status != "Resolved" && complaint.deadlineTimestamp != null && complaint.deadlineTimestamp.seconds < now.seconds) {
                notifyHigherAuthorities(complaint)
            }
        }
    }

    private fun notifyHigherAuthorities(complaint: Complaint) {
        val notificationId = "DEADLINE_${complaint.complaintId}"
        val data = mapOf(
            "title" to "DEADLINE MISSED",
            "message" to "Worker ${auth.currentUser?.email} failed to complete work on complaint ${complaint.complaintId} by deadline.",
            "workerEmail" to (auth.currentUser?.email ?: "Unknown"),
            "complaintId" to complaint.complaintId,
            "timestamp" to Timestamp.now()
        )
        db.collection("admin_notifications").document(notificationId).set(data)
    }

    private fun updateUI(complaints: List<Complaint>, updateStats: Boolean = true) {
        if (updateStats) {
            binding.tvTotalComplaints.text = complaints.size.toString()
            binding.tvPendingComplaints.text = complaints.count { it.status == "Pending" }.toString()
            binding.tvResolvedComplaints.text = complaints.count { it.status == "Resolved" }.toString()
        }

        val adapter = DepartmentComplaintAdapter(
            complaints,
            { complaint, newStatus, notes -> updateComplaint(complaint.complaintId, newStatus, notes) },
            { complaint, field -> 
                complaintToUpdate = complaint
                uploadField = field
                val intent = Intent(Intent.ACTION_GET_CONTENT)
                intent.type = "image/*"
                pickResolvedImageLauncher.launch(intent)
            },
            { complaint, field ->
                complaintToUpdate = complaint
                uploadField = field
                val intent = Intent(Intent.ACTION_GET_CONTENT)
                intent.type = "video/*"
                pickResolvedVideoLauncher.launch(intent)
            }
        )
        binding.rvDeptComplaints.adapter = adapter
    }

    private fun uploadVideo(complaintId: String, videoUri: Uri, field: String) {
        val fileName = UUID.randomUUID().toString()
        val folder = if (field.contains("Resolved", ignoreCase = true)) "resolved_videos" else "before_videos"
        val ref = storage.reference.child("$folder/$fileName")

        Toast.makeText(this, "Uploading Video...", Toast.LENGTH_SHORT).show()

        ref.putFile(videoUri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { url ->
                    val updates = mutableMapOf<String, Any>(
                        field to url.toString()
                    )
                    if (field == "resolvedVideoUrl") {
                        updates["status"] = "Resolved"
                        updates["resolvedTimestamp"] = Timestamp.now()
                    }
                    db.collection("complaints").document(complaintId)
                        .update(updates)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Video Uploaded Successfully", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Upload Failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun uploadImage(complaintId: String, imageUri: Uri, field: String) {
        val fileName = UUID.randomUUID().toString()
        val folder = if (field.contains("Resolved", ignoreCase = true)) "resolved_images" else "before_images"
        val ref = storage.reference.child("$folder/$fileName")

        Toast.makeText(this, "Uploading Photo...", Toast.LENGTH_SHORT).show()

        ref.putFile(imageUri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { url ->
                    val updates = mutableMapOf<String, Any>(
                        field to url.toString()
                    )
                    if (field == "resolvedImageUrl") {
                        updates["status"] = "Resolved"
                        updates["resolvedTimestamp"] = Timestamp.now()
                    }
                    db.collection("complaints").document(complaintId)
                        .update(updates)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Photo Uploaded Successfully", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Upload Failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun logoutUser() {
        auth.signOut()
        val intent = Intent(this, RoleSelectionActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun updateComplaint(id: String, status: String, notes: String) {
        val updates = mutableMapOf<String, Any>(
            "status" to status,
            "workNotes" to notes
        )
        
        if (status == "Resolved") {
            updates["resolvedTimestamp"] = Timestamp.now()
        }

        db.collection("complaints").document(id)
            .update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Complaint Updated", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            logoutUser()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
