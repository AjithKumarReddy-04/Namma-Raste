package com.ajith.nammaraste.ui.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ajith.nammaraste.data.db.FaultReport
import com.ajith.nammaraste.databinding.ItemAdminReportBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import java.io.File
import coil.load

class AdminReportAdapter(
    private val onUpdateStatus: (FaultReport, String, String) -> Unit
) : ListAdapter<FaultReport, AdminReportAdapter.ViewHolder>(AdminReportDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminReportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemAdminReportBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(report: FaultReport) {
            binding.tvTicketId.text = report.ticketId
            binding.tvFaultType.text = report.faultType
            binding.tvDate.text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(report.timestamp))
            binding.tvCurrentStatus.text = "Status: ${report.status}"

            if (report.photoPath.isNotEmpty()) {
                binding.ivFaultImage.load(File(report.photoPath)) {
                    crossfade(true)
                }
                binding.ivFaultImage.setOnClickListener {
                    val dialog = android.app.Dialog(itemView.context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
                    val imageView = android.widget.ImageView(itemView.context)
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
            }

            val colorStr = when (report.severity) {
                "HIGH" -> "#EF5350"
                "MEDIUM" -> "#FFA726"
                "LOW" -> "#66BB6A"
                else -> "#B0BEC5"
            }
            binding.chipSeverity.setCardBackgroundColor(Color.parseColor(colorStr))
            binding.tvSeverityLabel.text = report.severity

            val statuses = arrayOf("SUBMITTED", "UNDER_REVIEW", "WORK_IN_PROGRESS", "RESOLVED")
            val adapter = ArrayAdapter(binding.root.context, android.R.layout.simple_dropdown_item_1line, statuses)
            binding.spinnerStatus.adapter = adapter
            
            val statusIndex = statuses.indexOf(report.status)
            if (statusIndex >= 0) binding.spinnerStatus.setSelection(statusIndex)

            binding.etResolutionNote.setText(report.resolutionNote)

            binding.btnSave.setOnClickListener {
                val newStatus = binding.spinnerStatus.selectedItem.toString()
                val note = binding.etResolutionNote.text.toString()
                onUpdateStatus(report, newStatus, note)
            }

            binding.ivCopyTicket.setOnClickListener {
                val clipboard = itemView.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = android.content.ClipData.newPlainText("Ticket ID", report.ticketId)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(itemView.context, "Ticket ID copied: ${report.ticketId}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class AdminReportDiffCallback : DiffUtil.ItemCallback<FaultReport>() {
    override fun areItemsTheSame(oldItem: FaultReport, newItem: FaultReport): Boolean {
        return oldItem.ticketId == newItem.ticketId
    }

    override fun areContentsTheSame(oldItem: FaultReport, newItem: FaultReport): Boolean {
        return oldItem == newItem
    }
}
