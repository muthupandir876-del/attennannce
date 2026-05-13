package com.attenance.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.attenance.app.databinding.FragmentProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val uid get() = auth.currentUser?.uid ?: ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // திரையைத் திறக்கும்போது டேட்டாவை லோட் செய்யவும்
        loadUserData()

        // Update பட்டன் செயல்பாடு
        binding.btnUpdate.setOnClickListener {
            val newName = binding.etName.text.toString().trim()
            val newMobile = binding.etMobile.text.toString().trim()

            // வேலிடேஷன் (Validation)
            if (newName.isEmpty()) {
                binding.etName.error = "பெயரை உள்ளிடவும்"
                return@setOnClickListener
            }

            if (newMobile.length != 10) {
                binding.etMobile.error = "சரியான 10 இலக்க மொபைல் எண் தேவை"
                return@setOnClickListener
            }

            updateUserProfile(newName, newMobile)
        }
    }

    private fun loadUserData() {
        if (uid.isEmpty()) return

        setLoading(true)
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                setLoading(false)
                if (doc.exists()) {
                    binding.etName.setText(doc.getString("name") ?: "")
                    binding.etMobile.setText(doc.getString("mobile") ?: "")
                    binding.tvEmail.text = doc.getString("email") ?: "No Email Found"
                }
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateUserProfile(name: String, mobile: String) {
        setLoading(true)

        val updates = mapOf(
            "name" to name,
            "mobile" to mobile
        )

        db.collection("users").document(uid)
            .update(updates)
            .addOnSuccessListener {
                setLoading(false)
                Toast.makeText(requireContext(), "✅ விவரங்கள் வெற்றிகரமாகப் புதுப்பிக்கப்பட்டது!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(requireContext(), "புதுப்பிப்பதில் தோல்வி: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // ProgressBar மற்றும் பட்டன் நிலையை மாற்றும் வசதி
    private fun setLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnUpdate.isEnabled = false
            binding.btnUpdate.alpha = 0.7f
        } else {
            binding.progressBar.visibility = View.GONE
            binding.btnUpdate.isEnabled = true
            binding.btnUpdate.alpha = 1.0f
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}