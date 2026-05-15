package com.ajith.nammaraste.ui.tracker

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.ajith.nammaraste.databinding.FragmentTrackerBinding
import coil.load
import java.io.File

class TrackerFragment : Fragment() {

    private var _binding: FragmentTrackerBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: TrackerViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[TrackerViewModel::class.java]

        binding.btnTrack.setOnClickListener {
            val ticketId = binding.etTicketId.text.toString().trim()
            if (ticketId.isNotEmpty()) {
                viewModel.fetchReport(ticketId)
            } else {
                Toast.makeText(requireContext(), "Please enter a Ticket ID", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.reportResult.observe(viewLifecycleOwner) { report ->
            if (report != null) {
                binding.cvReportDetails.visibility = View.VISIBLE
                binding.tvFaultType.text = report.faultType
                binding.tvSeverity.text = report.severity
                binding.tvTimestamp.text = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(report.timestamp))
                binding.tvStatus.text = report.status
                binding.tvResolutionNote.text = report.resolutionNote.ifEmpty { "No notes yet" }
                
                if (report.photoPath.isNotEmpty()) {
                    binding.ivFaultImage.visibility = View.VISIBLE
                    binding.ivFaultImage.load(File(report.photoPath)) {
                        crossfade(true)
                    }
                    binding.ivFaultImage.setOnClickListener {
                        val dialog = android.app.Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
                        val imageView = android.widget.ImageView(requireContext())
                        imageView.layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        imageView.scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                        imageView.load(File(report.photoPath))
                        imageView.setOnClickListener { dialog.dismiss() }
                        dialog.setContentView(imageView)
                        dialog.show()
                    }
                } else {
                    binding.ivFaultImage.visibility = View.GONE
                }
                
                updateStepper(report.status)
            } else {
                binding.cvReportDetails.visibility = View.GONE
                Toast.makeText(requireContext(), "Ticket ID not found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateStepper(status: String) {
        val colorSaffron = Color.parseColor("#E87722")
        val colorGreen = Color.parseColor("#81C784")
        val colorGray = Color.parseColor("#B0BEC5")

        binding.stepSubmitted.setBackgroundColor(if (status == "SUBMITTED") colorSaffron else colorGreen)
        binding.stepUnderReview.setBackgroundColor(when (status) {
            "SUBMITTED" -> colorGray
            "UNDER_REVIEW" -> colorSaffron
            else -> colorGreen
        })
        binding.stepWip.setBackgroundColor(when (status) {
            "SUBMITTED", "UNDER_REVIEW" -> colorGray
            "WORK_IN_PROGRESS" -> colorSaffron
            else -> colorGreen
        })
        binding.stepResolved.setBackgroundColor(when (status) {
            "RESOLVED" -> colorGreen
            else -> colorGray
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
