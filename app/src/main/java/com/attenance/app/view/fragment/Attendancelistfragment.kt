package com.attenance.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.attenance.app.databinding.FragmentAttendanceListBinding
import com.attenance.app.view.adapter.AttendanceAdapter
import com.attenance.app.view.model.AttendanceModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AttendanceListFragment : Fragment() {

    private var _binding: FragmentAttendanceListBinding? = null
    private val binding get() = _binding!!
    private val db  = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val uid get() = auth.currentUser?.uid ?: ""
    private lateinit var adapter: AttendanceAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAttendanceListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadAttendance()
    }

    private fun setupRecyclerView() {
        adapter = AttendanceAdapter()
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AttendanceListFragment.adapter
        }
    }

    private fun loadAttendance() {
        if (uid.isEmpty()) return

        binding.progressBar.visibility = View.VISIBLE

        // ✅ புதிய பாத்: users -> {uid} -> attendance
        // புதிய பதிவுகள் முதலில் தெரிய 'timestamp' மூலம் Sort செய்துள்ளேன்
        db.collection("users")
            .document(uid)
            .collection("attendance")
            .get()
            .addOnSuccessListener { snap ->
                binding.progressBar.visibility = View.GONE

                val list = snap.documents.mapNotNull { doc ->
                    doc.toObject(AttendanceModel::class.java)
                }

                if (list.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    adapter.submitList(emptyList())
                } else {
                    binding.tvEmpty.visibility = View.GONE
                    adapter.submitList(list)
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}