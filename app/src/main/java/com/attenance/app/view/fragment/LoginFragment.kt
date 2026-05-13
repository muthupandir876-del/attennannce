// LoginFragment.kt
package com.attenance.app.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.attenance.app.R
import com.attenance.app.databinding.FragmentLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

// ... மற்ற இம்போர்ட்கள்

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Login button
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Email & Password உள்ளிடவும்", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.progressBar.visibility = View.VISIBLE
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    binding.progressBar.visibility = View.GONE

                    val userEmail = result.user?.email

                    // ✅ நேவிகேஷன் செய்யும்போது லாகின் ஸ்கிரீனை நீக்க NavOptions-ஐப் பயன்படுத்துகிறோம்
                    val navOptions = androidx.navigation.NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true) // லாகின் ஸ்கிரீனை முழுமையாக நீக்கும்
                        .build()

                    if (userEmail == "rajendran@gmail.com") {
                        // Admin பக்கத்திற்குச் செல்லவும்
                        findNavController().navigate(R.id.adminAllUserListFragment, null, navOptions)
                    } else {
                        // User பக்கத்திற்குச் செல்லவும்
                        findNavController().navigate(R.id.attendanceFragment, null, navOptions)
                    }
                }
                .addOnFailureListener { e ->
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Login தோல்வி: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        // Go to Register
        binding.tvGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.registerFragment)
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}