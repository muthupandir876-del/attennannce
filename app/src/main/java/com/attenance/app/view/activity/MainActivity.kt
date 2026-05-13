package com.attenance.app.view.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.attenance.app.R
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private lateinit var navController: androidx.navigation.NavController // navController-ஐ மேலேயே define செய்யவும்

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val navGraph = navController.navInflater.inflate(R.navigation.nav_graph)

        // Current User மற்றும் அவர்களின் Email-ஐச் சரிபார்க்கிறோம்
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // ✅ மின்னஞ்சல் rajedran@gmail.com ஆக இருந்தால் Admin பக்கத்திற்குச் செல்லும்
            if (currentUser.email == "rajendran@gmail.com") {
                navGraph.setStartDestination(R.id.adminAllUserListFragment)
            } else {
                // ✅ மற்றவர்களுக்கு AttendanceFragment செல்லும்
                navGraph.setStartDestination(R.id.attendanceFragment)
            }
        } else {
            // லாகின் செய்யவில்லை என்றால் LoginFragment
            navGraph.setStartDestination(R.id.loginFragment)
        }

        navController.setGraph(navGraph, null)
    }
    // ✅ Admin Attendance List-க்குச் செல்ல இந்த பங்க்ஷனைப் பயன்படுத்தவும்
    fun navigateToAdminAttendance(bundle: Bundle? = null) {
        navController.navigate(R.id.adminAttendanceListFragment, bundle)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}