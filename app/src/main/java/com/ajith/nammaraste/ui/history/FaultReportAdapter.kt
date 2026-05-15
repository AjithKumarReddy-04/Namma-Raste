package com.ajith.nammaraste.ui.history

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ajith.nammaraste.data.db.FaultReport
import com.ajith.nammaraste.databinding.ItemFaultReportBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import java.io.File
import coil.load

class FaultReportAdapter(private val onItemClick: (String) -> Unit) :
    ListAdapter<FaultReport, FaultReportAdapter.ViewHolder>(FaultReportDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFaultReportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemFaultReportBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(report: FaultReport) {
            binding.tvTicketId.text = report.ticketId
            binding.tvFaultType.text = report.faultType
            binding.tvStatus.text = report.status
            binding.tvDate.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(report.timestamp))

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

            // Severity Chip color
            val colorStr = when (report.severity) {
                "HIGH" -> "#EF5350"
                "MEDIUM" -> "#FFA726"
                "LOW" -> "#66BB6A"
                else -> "#B0BEC5"
            }
            binding.chipSeverity.setCardBackgroundColor(Color.parseColor(colorStr))
            binding.tvSeverityLabel.text = report.severity

            binding.root.setOnClickListener {
                onItemClick(report.ticketId)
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

class FaultReportDiffCallback : DiffUtil.ItemCallback<FaultReport>() {
    override fun areItemsTheSame(oldItem: FaultReport, newItem: FaultReport): Boolean {
        return oldItem.ticketId == newItem.ticketId
    }

    override fun areContentsTheSame(oldItem: FaultReport, newItem: FaultReport): Boolean {
        return oldItem == newItem
    }
}
