package com.attenance.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.attenance.app.R
import com.attenance.app.databinding.FragmentAdminAllUserListBinding
import com.attenance.app.view.adapter.UserAdapter
import com.attenance.app.view.model.UserModel
import com.google.firebase.firestore.FirebaseFirestore

// AdminAllUserListFragment.kt
class AdminAllUserListFragment : Fragment() {

    private lateinit var binding: FragmentAdminAllUserListBinding
    private val db = FirebaseFirestore.getInstance()
    private lateinit var userAdapter: UserAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentAdminAllUserListBinding.inflate(inflater, container, false)

        setupRecyclerView()
        loadUsers()

        return binding.root
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter { user ->
            // ✅ ஒரு பயனர் மீது கிளிக் செய்யும் போது நடக்கும் செயல்
            val bundle = Bundle().apply {
                putString("user_uid", user.uid)
                putString("user_name", user.name)
            }
            findNavController().navigate(
                R.id.action_adminAllUserListFragment_to_adminAttendanceFragment,
                bundle
            )
        }
        binding.rvUserList.adapter = userAdapter
        binding.rvUserList.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun loadUsers() {
        db.collection("users").addSnapshotListener { value, error ->
            if (error != null) return@addSnapshotListener
            val userList = value?.toObjects(UserModel::class.java) ?: emptyList()
            userAdapter.submitList(userList)
        }
    }
}