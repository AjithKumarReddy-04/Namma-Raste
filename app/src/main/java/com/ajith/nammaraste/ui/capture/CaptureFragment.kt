package com.ajith.nammaraste.ui.capture

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ajith.nammaraste.databinding.FragmentCaptureBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CaptureFragment : Fragment() {

    private var _binding: FragmentCaptureBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: CaptureViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        if (cameraGranted) {
            startCamera()
        } else {
            Toast.makeText(requireContext(), "Camera permission required.", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCaptureBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel = ViewModelProvider(this)[CaptureViewModel::class.java]
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        cameraExecutor = Executors.newSingleThreadExecutor()

        setupSpinners()

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        binding.btnCapture.setOnClickListener {
            takePhoto()
        }
        
        viewModel.submissionResult.observe(viewLifecycleOwner) { ticketId ->
            if (ticketId != null) {
                // Auto-copy to clipboard
                val clipboard = requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("Ticket ID", ticketId)
                clipboard.setPrimaryClip(clip)
                
                Toast.makeText(requireContext(), "Saved! Ticket ID $ticketId copied to clipboard.", Toast.LENGTH_LONG).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun setupSpinners() {
        val types = arrayOf("Pothole", "Streetlight", "Other")
        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, types)
        binding.spinnerFaultType.setAdapter(typeAdapter)

        val severities = arrayOf("Low", "Medium", "High")
        val severityAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, severities)
        binding.spinnerSeverity.setAdapter(severityAdapter)
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder().build()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    viewLifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
                )
            } catch (exc: Exception) {
                Log.e("CaptureFragment", "Use case binding failed", exc)
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    @SuppressLint("MissingPermission")
    private fun takePhoto() {
        val imageCapture = imageCapture ?: return
        val photoFile = File(
            requireContext().externalMediaDirs.firstOrNull(),
            "NR_${System.currentTimeMillis()}.jpg"
        )
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val faultType = binding.spinnerFaultType.selectedItem?.toString()?.uppercase() ?: ""
                    val severity = binding.spinnerSeverity.selectedItem?.toString()?.uppercase() ?: ""
                    
                    if (faultType.isBlank() || severity.isBlank()) {
                        Toast.makeText(requireContext(), "Please select type and severity", Toast.LENGTH_SHORT).show()
                        return
                    }

                    if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                            .addOnSuccessListener { location: Location? ->
                                if (location != null) {
                                    viewModel.saveReport(photoFile.absolutePath, location.latitude, location.longitude, faultType, severity)
                                } else {
                                    Toast.makeText(requireContext(), "GPS unavailable — location not attached", Toast.LENGTH_SHORT).show()
                                    viewModel.saveReport(photoFile.absolutePath, 0.0, 0.0, faultType, severity)
                                }
                            }
                    } else {
                        Toast.makeText(requireContext(), "GPS unavailable — location not attached", Toast.LENGTH_SHORT).show()
                        viewModel.saveReport(photoFile.absolutePath, 0.0, 0.0, faultType, severity)
                    }
                }

                override fun onError(exc: ImageCaptureException) {
                    Log.e("CaptureFragment", "Photo capture failed: ${exc.message}", exc)
                }
            }
        )
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    override fun onDestroyView() {
        super.onDestroyView()
        cameraExecutor.shutdown()
        _binding = null
    }
}
