package com.attenance.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.attenance.app.databinding.FragmentAdminNotificationBinding
import com.attenance.app.view.adapter.NotificationAdapter
import com.attenance.app.view.model.NotificationModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AdminNotificationFragment : Fragment() {

    private var _binding: FragmentAdminNotificationBinding? = null
    private val binding get() = _binding!!

    private val db = FirebaseFirestore.getInstance()
    private val notificationList = mutableListOf<NotificationModel>()
    private lateinit var adapter: NotificationAdapter

    // முந்தைய பக்கத்திலிருந்து வரும் User ID-யைச் சேமிக்க
    private var targetUserId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminNotificationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Bundle-லிருந்து அட்மின் கிளிக் செய்த குறிப்பிட்ட User ID-யை எடுக்கிறோம்
        targetUserId = arguments?.getString("userId")

        setupRecyclerView()
        loadNotifications()

        // மெசேஜ் அனுப்பும் பட்டன்
        binding.btnSend.setOnClickListener {
            val msg = binding.etNotification.text.toString().trim()
            if (msg.isNotEmpty() && targetUserId != null) {
                sendNotification(msg)
            } else {
                Toast.makeText(requireContext(), "மெசேஜ் உள்ளிடவும் அல்லது User ID இல்லை", Toast.LENGTH_SHORT).show()
            }
        }

        // பின்னோக்கி செல்ல (Back button logic - optional)
        binding.btnBack?.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        adapter = NotificationAdapter(notificationList)
        binding.rvNotifications.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AdminNotificationFragment.adapter
        }
    }

    private fun sendNotification(message: String) {
        val id = db.collection("notifications").document().id

        // receiverId-யில் அந்த குறிப்பிட்ட யூசரின் ID-யைச் சேர்க்கிறோம்
        val data = NotificationModel(
            id = id,
            message = message,
            timestamp = System.currentTimeMillis(),
            receiverId = targetUserId ?: ""
        )


        db.collection("notifications").document(id).set(data)
            .addOnSuccessListener {
                binding.etNotification.text.clear()
                Toast.makeText(requireContext(), "மெசேஜ் அனுப்பப்பட்டது!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                binding.progressBar?.visibility = View.GONE
                Toast.makeText(requireContext(), "தோல்வி: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadNotifications() {
        if (targetUserId == null) return

        binding.progressBar?.visibility = View.VISIBLE

        // அந்த குறிப்பிட்ட யூசருக்கான மெசேஜ்களை மட்டும் பில்டர் செய்து காட்டுகிறது
        db.collection("notifications")
            .whereEqualTo("receiverId", targetUserId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                binding.progressBar?.visibility = View.GONE

                if (error != null) {
                    // குறிப்பு: Index error வந்தால் Logcat-ல் உள்ள லிங்க்கை கிளிக் செய்யவும்
                    return@addSnapshotListener
                }

                notificationList.clear()
                value?.forEach { doc ->
                    val item = doc.toObject(NotificationModel::class.java)
                    notificationList.add(item)
                }

                adapter.notifyDataSetChanged()

                // மெசேஜ்கள் இல்லையென்றால் empty text காட்டலாம்
                if (notificationList.isEmpty()) {
                    binding.tvNoData?.visibility = View.VISIBLE
                } else {
                    binding.tvNoData?.visibility = View.GONE
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}