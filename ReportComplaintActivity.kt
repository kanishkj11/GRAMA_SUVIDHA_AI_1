package com.example.aipoweredgrama_suvidhasmartvillageassistance

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.aipoweredgrama_suvidhasmartvillageassistance.databinding.ActivityReportComplaintBinding
import com.example.aipoweredgrama_suvidhasmartvillageassistance.models.Complaint
import com.example.aipoweredgrama_suvidhasmartvillageassistance.models.User
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.*
import kotlin.math.*

class ReportComplaintActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReportComplaintBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var storage: FirebaseStorage
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var citizenName: String = "Citizen"
    private var imageUri: Uri? = null
    private var videoUri: Uri? = null
    private var latitude: Double = 0.0
    private var longitude: Double = 0.0

    private val categories = arrayOf("Road Damage", "Garbage Issue", "Water Leakage", "Street Light Problem", "Drainage Issue", "Electricity Problem")
    private val streets = arrayOf(
        "Ramohalli Main Road", "Dodda Aladamara Road", "Kethohalli Road", "Channenahalli Cross", "Big Banyan Tree Road",
        "Anchepalya Main Road", "NICE Road Junction", "Tumkur Road Service Road", "Anchepalya Bus Stop Road",
        "Kumbalgodu Main Road", "Mysore Road", "Hejjala Road", "BEML Layout Road", "Kumbalgodu Bus Stand Road"
    )

    private fun autoDetectPriority(title: String, description: String, category: String): String {
        val highKeywords = listOf("emergency", "danger", "broken", "accident", "death", "severe", "flood", "fire", "electric shock")
        val combinedText = "$title $description".lowercase()
        
        if (highKeywords.any { combinedText.contains(it) } || category == "Electricity Problem" || category == "Water Leakage") {
            return "High"
        }
        
        if (combinedText.length > 50 || category == "Road Damage" || category == "Drainage Issue") {
            return "Medium"
        }
        
        return "Low"
    }

    private var currentVoiceTarget: EditText? = null

    private val voiceRecognitionLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val spokenText: String? = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)
            spokenText?.let {
                val existingText = currentVoiceTarget?.text.toString()
                if (existingText.isNotEmpty()) {
                    currentVoiceTarget?.setText("$existingText $it")
                } else {
                    currentVoiceTarget?.setText(it)
                }
            }
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            imageUri = result.data?.data
            binding.layoutMediaPreview.visibility = View.VISIBLE
            binding.ivSelectedImage.setImageURI(imageUri)
            binding.ivSelectedImage.visibility = View.VISIBLE
        }
    }

    private val pickVideoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            videoUri = result.data?.data
            binding.layoutMediaPreview.visibility = View.VISIBLE
            binding.tvVideoSelected.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportComplaintBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { 
            finish()
        }

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        storage = FirebaseStorage.getInstance()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        fetchCitizenName()
        setupSpinners()

        binding.btnPickImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        binding.btnPickVideo.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "video/*"
            pickVideoLauncher.launch(intent)
        }

        binding.btnGetLocation.setOnClickListener {
            getLocation()
        }

        binding.btnSubmitComplaint.setOnClickListener {
            checkDuplicatesAndSubmit()
        }

        setupVoiceInput()
    }

    private fun setupVoiceInput() {
        binding.tilComplaintTitle.setEndIconOnClickListener {
            showLanguageDialog(binding.etComplaintTitle)
        }

        binding.tilComplaintDescription.setEndIconOnClickListener {
            showLanguageDialog(binding.etComplaintDescription)
        }
    }

    private fun showLanguageDialog(target: EditText) {
        val languages = arrayOf(
            getString(R.string.lang_english),
            getString(R.string.lang_hindi),
            getString(R.string.lang_kannada)
        )
        val languageCodes = arrayOf("en-US", "hi-IN", "kn-IN")

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.select_voice_language))
            .setItems(languages) { _, which ->
                startVoiceInput(languageCodes[which], target)
            }
            .show()
    }

    private fun startVoiceInput(languageCode: String, target: EditText) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 200)
            return
        }

        currentVoiceTarget = target
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.speak_now))
        }
        try {
            voiceRecognitionLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Speech recognition not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkDuplicatesAndSubmit() {
        val category = binding.spinnerCategory.selectedItem.toString()
        val street = binding.spinnerStreet.selectedItem.toString()
        val description = binding.etComplaintDescription.text.toString().trim()

        binding.btnSubmitComplaint.isEnabled = false
        Toast.makeText(this, "AI Analysis: Checking for fake or duplicate reports...", Toast.LENGTH_SHORT).show()

        db.collection("complaints")
            .whereEqualTo("category", category)
            .whereEqualTo("streetName", street)
            .get()
            .addOnSuccessListener { result ->
                val complaints = result.toObjects(Complaint::class.java)
                
                // Advanced Duplicate Check (AI Logic)
                val isDuplicate = complaints.any { existing ->
                    if (existing.status == "Resolved") return@any false
                    
                    // 1. Check textual similarity (very basic AI logic)
                    val similarity = calculateSimilarity(description, existing.description)
                    
                    // 2. Check location proximity (within ~100 meters)
                    val distance = if (this@ReportComplaintActivity.latitude != 0.0 && existing.latitude != 0.0) {
                        calculateDistance(this@ReportComplaintActivity.latitude, this@ReportComplaintActivity.longitude, existing.latitude, existing.longitude)
                    } else Double.MAX_VALUE

                    similarity > 0.7 || distance < 100
                }

                if (isDuplicate) {
                    binding.btnSubmitComplaint.isEnabled = true
                    showDuplicateDialog()
                } else {
                    submitComplaint()
                }
            }
            .addOnFailureListener {
                submitComplaint()
            }
    }

    private fun showDuplicateDialog() {
        AlertDialog.Builder(this)
            .setTitle("Possible Duplicate Detected")
            .setMessage("Our AI system has detected a similar issue already reported in this area. To prevent spam, please check the 'History' tab. If you believe this is a different issue, try providing more details.")
            .setPositiveButton("View History") { _, _ -> finish() }
            .setNegativeButton("Got it", null)
            .show()
    }

    private fun calculateSimilarity(s1: String, s2: String): Double {
        val set1 = s1.lowercase().split(" ").toSet()
        val set2 = s2.lowercase().split(" ").toSet()
        val intersection = set1.intersect(set2).size
        val union = set1.union(set2).size
        return if (union == 0) 0.0 else intersection.toDouble() / union
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0 // meters
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    private fun fetchCitizenName() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get().addOnSuccessListener {
            val user = it.toObject(User::class.java)
            citizenName = user?.fullName ?: "Citizen"
        }
    }

    private fun setupSpinners() {
        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = catAdapter

        val streetAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, streets)
        streetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStreet.adapter = streetAdapter

        // System decides priority now
        binding.spinnerPriority.visibility = View.GONE
        binding.tvPriorityLabel.visibility = View.GONE
    }

    private fun getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                latitude = location.latitude
                longitude = location.longitude
                binding.tvLocationStatus.text = getString(R.string.location_tagged, latitude.toString(), longitude.toString())
                Toast.makeText(this, "Location Tagged Successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Unable to get location. Make sure GPS is ON.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun submitComplaint() {
        val title = binding.etComplaintTitle.text.toString().trim()
        val description = binding.etComplaintDescription.text.toString().trim()
        val landmark = binding.etLandmark.text.toString().trim()
        val ward = binding.etWardNumber.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val street = binding.spinnerStreet.selectedItem.toString()
        val priority = autoDetectPriority(title, description, category)
        val userId = auth.currentUser?.uid ?: return

        if (title.isEmpty() || description.isEmpty() || ward.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            binding.btnSubmitComplaint.isEnabled = true
            return
        }

        Toast.makeText(this, "Submitting...", Toast.LENGTH_SHORT).show()

        uploadMediaAndSubmit(title, description, landmark, ward, category, street, priority, userId)
    }

    private fun uploadMediaAndSubmit(title: String, description: String, landmark: String, ward: String, category: String, street: String, priority: String, userId: String) {
        if (imageUri == null && videoUri == null) {
            saveToFirestore("", "", title, description, landmark, ward, category, street, priority, userId)
            return
        }

        var uploadedImageUrl = ""
        var uploadedVideoUrl = ""
        var uploadCount = 0
        val totalToUpload = (if (imageUri != null) 1 else 0) + (if (videoUri != null) 1 else 0)

        fun checkFinish() {
            uploadCount++
            if (uploadCount == totalToUpload) {
                saveToFirestore(uploadedImageUrl, uploadedVideoUrl, title, description, landmark, ward, category, street, priority, userId)
            }
        }

        imageUri?.let { uri ->
            val ref = storage.reference.child("complaint_images/${UUID.randomUUID()}")
            ref.putFile(uri).addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { url ->
                    uploadedImageUrl = url.toString()
                    checkFinish()
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Image Upload Failed", Toast.LENGTH_SHORT).show()
                binding.btnSubmitComplaint.isEnabled = true
            }
        }

        videoUri?.let { uri ->
            val ref = storage.reference.child("complaint_videos/${UUID.randomUUID()}")
            ref.putFile(uri).addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { url ->
                    uploadedVideoUrl = url.toString()
                    checkFinish()
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Video Upload Failed", Toast.LENGTH_SHORT).show()
                binding.btnSubmitComplaint.isEnabled = true
            }
        }
    }

    private fun saveToFirestore(imageUrl: String, videoUrl: String, title: String, description: String, landmark: String, ward: String, category: String, street: String, priority: String, userId: String) {
        val assignedDept = when (category) {
            "Road Damage" -> "Road Department"
            "Water Leakage" -> "Water Department"
            "Street Light Problem" -> "Street Light Department"
            "Garbage Issue" -> "Sanitation Department"
            "Drainage Issue" -> "Drainage Department"
            "Electricity Problem" -> "Electricity Department"
            else -> "General Department"
        }

        val complaintId = "GS-${(100000..999999).random()}"
        val now = Timestamp.now()
        val calendar = Calendar.getInstance()
        calendar.time = now.toDate()
        calendar.add(Calendar.DAY_OF_YEAR, 3)
        val deadline = Timestamp(calendar.time)

        val complaint = Complaint(
            complaintId = complaintId,
            userId = userId,
            citizenName = citizenName,
            title = title,
            description = description,
            category = category,
            assignedDepartment = assignedDept,
            streetName = street,
            priority = priority,
            timestamp = now,
            status = "Pending",
            imageUrl = imageUrl,
            videoUrl = videoUrl,
            latitude = latitude,
            longitude = longitude,
            deadlineTimestamp = deadline,
            landmark = landmark,
            wardNumber = ward
        )

        db.collection("complaints").document(complaintId).set(complaint)
            .addOnSuccessListener {
                Toast.makeText(this, "Complaint Submitted Successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                binding.btnSubmitComplaint.isEnabled = true
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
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
