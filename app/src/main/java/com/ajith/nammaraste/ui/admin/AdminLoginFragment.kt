package com.ajith.nammaraste.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ajith.nammaraste.R
import com.ajith.nammaraste.databinding.FragmentAdminLoginBinding
import com.ajith.nammaraste.utils.PinManager

class AdminLoginFragment : Fragment() {

    private var _binding: FragmentAdminLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val isPinSet = PinManager.isPinSet(requireContext())
        if (isPinSet) {
            binding.tvTitle.text = "Enter Admin PIN"
            binding.btnAction.text = "Login"
        } else {
            binding.tvTitle.text = "Set Admin PIN"
            binding.btnAction.text = "Set PIN"
        }

        binding.btnAction.setOnClickListener {
            val pin = binding.etPin.text.toString()
            if (pin.length != 4) {
                Toast.makeText(requireContext(), "PIN must be 4 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isPinSet) {
                if (PinManager.verifyPin(requireContext(), pin)) {
                    findNavController().navigate(R.id.action_adminLoginFragment_to_adminDashboardFragment)
                } else {
                    Toast.makeText(requireContext(), "Incorrect PIN", Toast.LENGTH_SHORT).show()
                }
            } else {
                PinManager.setPin(requireContext(), pin)
                Toast.makeText(requireContext(), "PIN Set Successfully", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_adminLoginFragment_to_adminDashboardFragment)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
