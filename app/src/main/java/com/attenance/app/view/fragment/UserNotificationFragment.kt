package com.attenance.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.attenance.app.databinding.FragmentUserNotificationBinding
import com.attenance.app.view.adapter.NotificationAdapter
import com.attenance.app.view.model.NotificationModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

import com.google.firebase.auth.FirebaseAuth

class UserNotificationFragment : Fragment() {

    private var _binding: FragmentUserNotificationBinding? = null
    private val binding get() = _binding!!

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance() // ✅ Auth-ஐ இங்கே சேர்க்கவும்
    private lateinit var notificationAdapter: NotificationAdapter
    private val notificationList = mutableListOf<NotificationModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserNotificationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadNotifications()

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        notificationAdapter = NotificationAdapter(notificationList)
        binding.rvUserNotifications.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notificationAdapter
        }
    }

    private fun loadNotifications() {
        val currentUserId = auth.currentUser?.uid // ✅ லாகின் செய்துள்ள யூசரின் ID

        if (currentUserId == null) {
            binding.tvNoNotifications.visibility = View.VISIBLE
            binding.tvNoNotifications.text = "User not logged in"
            return
        }

        binding.progressBar.visibility = View.VISIBLE

        // ✅ 'receiverId' என்பது உங்கள் NotificationModel-ல் அட்மின் சேமிக்கும் ID-யாக இருக்க வேண்டும்
        db.collection("notifications")
            .whereEqualTo("receiverId", currentUserId) // 👈 இந்த யூசருக்கான மெசேஜை மட்டும் எடுக்கும்
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                binding.progressBar.visibility = View.GONE

                if (error != null) {
                    // Index எர்ரர் வந்தால் Logcat-ல் இருக்கும் லிங்கை கிளிக் செய்யவும்
                    return@addSnapshotListener
                }

                notificationList.clear()
                value?.forEach { doc ->
                    val item = doc.toObject(NotificationModel::class.java)
                    notificationList.add(item)
                }

                notificationAdapter.notifyDataSetChanged()

                if (notificationList.isEmpty()) {
                    binding.tvNoNotifications.visibility = View.VISIBLE
                } else {
                    binding.tvNoNotifications.visibility = View.GONE
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}