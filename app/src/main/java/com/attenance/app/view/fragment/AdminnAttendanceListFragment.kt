package com.attenance.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.attenance.app.R
import com.attenance.app.adapter.AttendanceListAdapter
import com.attenance.app.databinding.FragmentAdminattendanceListBinding
import com.attenance.app.model.AttendanceRecord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

class AdminnAttendanceListFragment : Fragment() {

    private var _binding: FragmentAdminattendanceListBinding? = null
    private val binding get() = _binding!!
    private var receivedUserUid: String? = null

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var adapter: AttendanceListAdapter
    private var attendanceList = mutableListOf<AttendanceRecord>()
    private var filteredList = mutableListOf<AttendanceRecord>()

    // Filter variables
    private var selectedFilter = "ALL"
    private var startDate: Long = 0
    private var endDate: Long = 0
    private var searchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminattendanceListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilterButtons()
        setupDateRangePicker()
        setupSearchView()
// ✅ UID இருந்தால் மட்டும் டேட்டாவை லோட் செய்யவும்
        if (receivedUserUid != null) {
            loadAttendanceData(receivedUserUid!!)
        } else {
            Toast.makeText(requireContext(), "User ID not found!", Toast.LENGTH_SHORT).show()
        }
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        // onViewCreated-க்குள் இதைப் பயன்படுத்தவும்
        // onViewCreated-க்குள் இந்த மாற்றத்தைச் செய்யவும்
        binding.notif.setOnClickListener {
            if (receivedUserUid != null) {
                val bundle = Bundle().apply {
                    putString("userId", receivedUserUid) // ✅ 'userId' என்ற பெயரில் UID-ஐ அனுப்புகிறோம்
                }
                findNavController().navigate(
                    R.id.action_adminAttendanceListFragment_to_adminNotificationFragment,
                    bundle
                )
            } else {
                Toast.makeText(requireContext(), "User ID missing!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ─── RecyclerView Setup ────────────────────────────
    private fun setupRecyclerView() {
        adapter = AttendanceListAdapter(filteredList) { record ->
            navigateToDetail(record)
        }
        binding.rvAttendanceList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAttendanceList.adapter = adapter
    }
    // ✅ கிளிக் செய்த பயனரின் UID-ஐ சேமிக்க

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ✅ முந்தைய பக்கத்திலிருந்து அனுப்பப்பட்ட UID-ஐப் பெறுதல்
        arguments?.let {
            receivedUserUid = it.getString("user_uid")
        }
    }
    // ─── Filter Button Setup ───────────────────────────
    private fun setupFilterButtons() {
        binding.btnFilterAll.setOnClickListener {
            selectedFilter = "ALL"
            updateFilterButtonStates()
            applyFilters()
        }

        binding.btnFilterPresent.setOnClickListener {
            selectedFilter = "PRESENT"
            updateFilterButtonStates()
            applyFilters()
        }

        binding.btnFilterAbsent.setOnClickListener {
            selectedFilter = "ABSENT"
            updateFilterButtonStates()
            applyFilters()
        }

        binding.btnFilterLeave.setOnClickListener {
            selectedFilter = "LEAVE"
            updateFilterButtonStates()
            applyFilters()
        }
    }

    private fun updateFilterButtonStates() {
        val selectedColor = android.R.color.holo_blue_bright
        val defaultColor = android.R.color.darker_gray

        binding.btnFilterAll.setBackgroundColor(
            requireContext().getColor(
                if (selectedFilter == "ALL") selectedColor else defaultColor
            )
        )
        binding.btnFilterPresent.setBackgroundColor(
            requireContext().getColor(
                if (selectedFilter == "PRESENT") selectedColor else defaultColor
            )
        )
        binding.btnFilterAbsent.setBackgroundColor(
            requireContext().getColor(
                if (selectedFilter == "ABSENT") selectedColor else defaultColor
            )
        )
        binding.btnFilterLeave.setBackgroundColor(
            requireContext().getColor(
                if (selectedFilter == "LEAVE") selectedColor else defaultColor
            )
        )
    }

    // ─── Date Range Picker ─────────────────────────────
    private fun setupDateRangePicker() {
        binding.tvStartDate.setOnClickListener {
            showDatePickerDialog { selectedDate ->
                startDate = selectedDate
                val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(selectedDate))
                binding.tvStartDate.text = "Start: $dateStr"
                applyFilters()
            }
        }

        binding.tvEndDate.setOnClickListener {
            showDatePickerDialog { selectedDate ->
                endDate = selectedDate
                val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(selectedDate))
                binding.tvEndDate.text = "End: $dateStr"
                applyFilters()
            }
        }

        binding.btnClearDateRange.setOnClickListener {
            startDate = 0
            endDate = 0
            binding.tvStartDate.text = "Start Date"
            binding.tvEndDate.text = "End Date"
            applyFilters()
        }
    }

    private fun showDatePickerDialog(onDateSelected: (Long) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        android.app.DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCal = Calendar.getInstance()
                selectedCal.set(selectedYear, selectedMonth, selectedDay, 0, 0, 0)
                onDateSelected(selectedCal.timeInMillis)
            },
            year, month, day
        ).show()
    }

    // ─── SearchView Setup ──────────────────────────────
    private fun setupSearchView() {
        binding.svSearch.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery = newText?.trim() ?: ""
                applyFilters()
                return true
            }
        })
    }

    // ─── Load Data from Firestore ──────────────────────
    private fun loadAttendanceData(uid: String) {
        binding.progressBar.visibility = View.VISIBLE

        // ✅ இப்போது நேரடியாக அந்த பயனர் (User) ஐடி-க்குள் சென்று அட்டெண்டன்ஸ் எடுக்கிறோம்
        db.collection("users")
            .document(uid)
            .collection("attendance")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                attendanceList.clear()

                for (doc in documents) {
                    val record = AttendanceRecord(
                        id = doc.id,
                        date = doc.getString("date") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        address = doc.getString("address") ?: "",
                        latitude = doc.getDouble("latitude") ?: 0.0,
                        longitude = doc.getDouble("longitude") ?: 0.0,
                        imageUrl = doc.getString("imageUrl") ?: "",
                        note = doc.getString("note") ?: "",
                        status = doc.getString("status") ?: "PRESENT" // Firestore-ல் சேமித்தபடி
                    )
                    attendanceList.add(record)
                }

                binding.progressBar.visibility = View.GONE
                applyFilters()

                if (attendanceList.isEmpty()) {
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.rvAttendanceList.visibility = View.GONE
                } else {
                    binding.tvEmptyState.visibility = View.GONE
                    binding.rvAttendanceList.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
    // ─── Determine Status ──────────────────────────────
    private fun determineStatus(doc: com.google.firebase.firestore.DocumentSnapshot): String {
        // You can add logic here based on check-in/check-out times or other criteria
        // For now, we'll check if image exists (present) or not (absent)
        return if (doc.getString("imageUrl")?.isNotEmpty() == true) "PRESENT" else "ABSENT"
    }

    // ─── Apply All Filters ────────────────────────────
    private fun applyFilters() {
        filteredList.clear()

        var tempList = attendanceList.toMutableList()

        // Filter by status
        if (selectedFilter != "ALL") {
            tempList = tempList.filter { it.status == selectedFilter }.toMutableList()
        }

        // Filter by date range
        if (startDate > 0 && endDate > 0) {
            tempList = tempList.filter { record ->
                record.timestamp in startDate..(endDate + 86400000) // Add 1 day to include end date
            }.toMutableList()
        } else if (startDate > 0) {
            tempList = tempList.filter { it.timestamp >= startDate }.toMutableList()
        } else if (endDate > 0) {
            tempList = tempList.filter { it.timestamp <= (endDate + 86400000) }.toMutableList()
        }

        // Filter by search query
        if (searchQuery.isNotEmpty()) {
            tempList = tempList.filter { record ->
                record.address.contains(searchQuery, ignoreCase = true) ||
                record.note.contains(searchQuery, ignoreCase = true) ||
                record.date.contains(searchQuery, ignoreCase = true)
            }.toMutableList()
        }

        filteredList.addAll(tempList)
        adapter.notifyDataSetChanged()

        // Show empty state if no results
        if (filteredList.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.tvEmptyState.text = "No records found matching your filters"
            binding.rvAttendanceList.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvAttendanceList.visibility = View.VISIBLE
        }

        updateRecordCount()
    }

    private fun updateRecordCount() {
        binding.tvRecordCount.text = "Showing ${filteredList.size} of ${attendanceList.size} records"
    }

    private fun navigateToDetail(record: AttendanceRecord) {
        val bundle = Bundle().apply {
            putString("recordId", record.id)
            putString("date", record.date)
            putString("address", record.address)
            putString("imageUrl", record.imageUrl)
            putString("note", record.note)
            putString("status", record.status)
            putDouble("latitude", record.latitude)
            putDouble("longitude", record.longitude)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
