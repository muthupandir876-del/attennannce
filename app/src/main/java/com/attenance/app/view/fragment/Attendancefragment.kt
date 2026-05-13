package com.attenance.app.view.fragment

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Looper
import android.provider.MediaStore
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.attenance.app.R
import com.attenance.app.databinding.FragmentAttendanceBinding
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class AttendanceFragment : Fragment() {

    private var _binding: FragmentAttendanceBinding? = null
    private val binding get() = _binding!!

    private val auth    = FirebaseAuth.getInstance()
    private val db      = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private lateinit var fusedLocation: FusedLocationProviderClient
    private var currentLatitude  = 0.0
    private var currentLongitude = 0.0
    private var imageUri: Uri? = null
    private var cameraImageUri: Uri? = null

    // ✅ GPS Settings-ல் இருந்து திரும்பி வந்தால் மீண்டும் location எடுக்க
    private val gpsSettingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // Settings-ல் இருந்து திரும்பி வந்தவுடன் மீண்டும் try பண்றோம்
        getLocation()
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            currentLatitude = location.latitude
            currentLongitude = location.longitude

            // Initialize Geocoder
            val geocoder = Geocoder(requireContext(), Locale.getDefault())

            try {
                // Get the address list (fetching 1 result is enough)
                val addresses = geocoder.getFromLocation(currentLatitude, currentLongitude, 1)

                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]

                    // You can customize how much detail to show
                    val addressText = address.getAddressLine(0)

                    // Update UI with the address
                    binding.tvLocation.text = "📍 $addressText"
                } else {
                    binding.tvLocation.text = "📍 Address not found"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                binding.tvLocation.text = "📍 Lat: $currentLatitude, Lng: $currentLongitude"
            }

            fusedLocation.removeLocationUpdates(this)
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            getLocation()
        } else {
            // ✅ Permission denied — Snackbar காட்டுறோம்
            showPermissionSnackbar()
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = cameraImageUri
            Glide.with(this).load(imageUri).into(binding.ivAttendanceImage)
            binding.ivAttendanceImage.visibility = View.VISIBLE
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            imageUri = it
            Glide.with(this).load(it).into(binding.ivAttendanceImage)
            binding.ivAttendanceImage.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAttendanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocation = LocationServices.getFusedLocationProviderClient(requireActivity())

        checkLocationPermission()

        binding.btnCamera.setOnClickListener { openCamera() }
        binding.btnGallery.setOnClickListener { galleryLauncher.launch("image/*") }
        binding.btnMarkAttendance.setOnClickListener { markAttendance() }
        binding.cardViewList.setOnClickListener {
            findNavController().navigate(R.id.action_attendanceFragment_to_attendanceListFragment)
        }
        binding.cardnnotification.setOnClickListener {
            findNavController().navigate(R.id.action_attendanceFragment_to_userNotificationFragment)
        }
        binding.cardProfile.setOnClickListener {
            findNavController().navigate(R.id.action_attendanceFragment_to_profileFragment)
        }
        binding.cardLogout.setOnClickListener {
            auth.signOut()
            findNavController().navigate(R.id.action_attendanceFragment_to_loginFragment)
        }
    }

    // ─── GPS On/Off Check ─────────────────────────────────
    private fun isGpsEnabled(): Boolean {
        val lm = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    // ✅ GPS Off — Snackbar with "GPS On" action button
    private fun showGpsSnackbar() {
        Snackbar.make(
            binding.root,
            "GPS Off ஆக உள்ளது — On செய்யவும்",
            Snackbar.LENGTH_INDEFINITE       // dismiss ஆகாமல் இருக்கும்
        ).setAction("GPS On செய்") {
            // ✅ Device Location Settings-க்கு அனுப்புகிறோம்
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            gpsSettingsLauncher.launch(intent)
        }
            .setActionTextColor(
                ContextCompat.getColor(requireContext(), android.R.color.holo_green_light)
            )
            .show()
    }

    // ✅ Permission denied — Snackbar with "Settings" action button
    private fun showPermissionSnackbar() {
        Snackbar.make(
            binding.root,
            "Location permission தேவை",
            Snackbar.LENGTH_INDEFINITE
        ).setAction("Settings திற") {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", requireContext().packageName, null)
            }
            startActivity(intent)
        }
            .setActionTextColor(
                ContextCompat.getColor(requireContext(), android.R.color.holo_orange_light)
            )
            .show()
    }

    // ─── Location ─────────────────────────────────────────
    private fun checkLocationPermission() {
        val fine = Manifest.permission.ACCESS_FINE_LOCATION
        if (ContextCompat.checkSelfPermission(requireContext(), fine)
            == PackageManager.PERMISSION_GRANTED
        ) {
            getLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(fine, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    private fun getLocation() {
        if (ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        // ✅ GPS off ஆக இருந்தால் Snackbar காட்டுறோம்
        if (!isGpsEnabled()) {
            binding.tvLocation.text = "📍 GPS Off உள்ளது"
            showGpsSnackbar()
            return
        }

        binding.tvLocation.text = "📍 Location தேடுகிறோம்..."

        fusedLocation.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    currentLatitude = location.latitude
                    currentLongitude = location.longitude

                    // Geocoder implementation
                    val geocoder = Geocoder(requireContext(), Locale.getDefault())

                    try {
                        val addresses = geocoder.getFromLocation(currentLatitude, currentLongitude, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val addressLine = addresses[0].getAddressLine(0)
                            binding.tvLocation.text = "📍 $addressLine"
                        } else {
                            binding.tvLocation.text = "📍 Lat: $currentLatitude, Lng: $currentLongitude"
                        }
                    } catch (e: Exception) {
                        // Network issue iruntha coordinates-ah back-up ah use pannikalam
                        binding.tvLocation.text = "📍 Lat: $currentLatitude, Lng: $currentLongitude"
                    }

                } else {
                    requestFreshLocation()
                }

            }
            .addOnFailureListener {
                requestFreshLocation()
            }
    }

    private fun requestFreshLocation() {
        if (ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        binding.tvLocation.text = "📍 GPS location எடுக்கிறோம்..."

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L
        ).apply {
            setMinUpdateIntervalMillis(2000L)
            setMaxUpdates(1)
        }.build()

        fusedLocation.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    // ─── Camera ───────────────────────────────────────────
    private fun openCamera() {
        val photoFile = createImageFile()
        cameraImageUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            photoFile
        )
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        cameraLauncher.launch(intent)
    }

    private fun createImageFile(): File {
        val timeStamp  = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        if (storageDir != null && !storageDir.exists()) storageDir.mkdirs()
        return File.createTempFile("IMG_${timeStamp}_", ".jpg", storageDir)
    }

    // ─── Mark Attendance ──────────────────────────────────
    private fun markAttendance() {
        val note = binding.etNote.text.toString().trim()

        if (currentLatitude == 0.0 && currentLongitude == 0.0) {
            if (!isGpsEnabled()) {
                showGpsSnackbar()
            } else {
                Toast.makeText(requireContext(), "Location தயார் இல்லை — கொஞ்சம் wait செய்யவும்", Toast.LENGTH_SHORT).show()
                getLocation()
            }
            return
        }
        if (imageUri == null) {
            Toast.makeText(requireContext(), "Photo எடுக்கவும் / தேர்வு செய்யவும்", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        val uid       = auth.currentUser!!.uid
        val timestamp = System.currentTimeMillis()
        val dateStr   = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(Date(timestamp))

        // Storage-ல் படம் சேமிக்கப்படும் இடம்
        val storageRef = storage.reference.child("attendance/$uid/$timestamp.jpg")

        storageRef.putFile(imageUri!!)
            .addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { downloadUrl ->

                    // Firestore-ல் சேமிக்கப்படும் தரவு
                    val record = hashMapOf(
                        "date"      to dateStr,
                        "timestamp" to timestamp,
                        "address"   to binding.tvLocation.text.toString(),
                        "latitude"  to currentLatitude,
                        "longitude" to currentLongitude,
                        "imageUrl"  to downloadUrl.toString(),
                        "note"      to note
                    )

                    // ✅ மாற்றம் இங்கே: users -> {uid} -> attendance என்ற அமைப்பில் சேமிக்கிறோம்
                    db.collection("users")
                        .document(uid)
                        .collection("attendance")
                        .add(record)
                        .addOnSuccessListener {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), "✅ Attendance சேமிக்கப்பட்டது!", Toast.LENGTH_SHORT).show()

                            // UI-ஐ ரீசெட் செய்கிறோம்
                            binding.etNote.setText("")
                            binding.ivAttendanceImage.visibility = View.GONE
                            imageUri = null
                        }
                        .addOnFailureListener { e ->
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Image upload தோல்வி: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        fusedLocation.removeLocationUpdates(locationCallback)
        _binding = null
    }
}