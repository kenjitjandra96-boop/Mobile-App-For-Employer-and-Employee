package com.example.projectmobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ApplicantAdapter(
    private val statuses: Array<String>,
    private val onStatusUpdate: (JobApplication, String) -> Unit
) : RecyclerView.Adapter<ApplicantAdapter.ApplicantViewHolder>() {

    private val applicants = mutableListOf<JobApplication>()

    fun submitList(newApplicants: List<JobApplication>) {
        applicants.clear()
        applicants.addAll(newApplicants)
        notifyDataSetChanged()
    }

    class ApplicantViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvApplicantName: TextView = itemView.findViewById(R.id.tvApplicantName)
        val tvApplicantEmail: TextView = itemView.findViewById(R.id.tvApplicantEmail)
        val spinnerStatus: Spinner = itemView.findViewById(R.id.spinnerStatus)
        val btnUpdateStatus: Button = itemView.findViewById(R.id.btnUpdateStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApplicantViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_applicant, parent, false)
        return ApplicantViewHolder(view)
    }

    override fun onBindViewHolder(holder: ApplicantViewHolder, position: Int) {
        val applicant = applicants[position]

        holder.tvApplicantName.text = applicant.applicantName
        holder.tvApplicantEmail.text = applicant.applicantEmail

        val spinnerAdapter = ArrayAdapter(
            holder.itemView.context,
            android.R.layout.simple_spinner_dropdown_item,
            statuses
        )
        holder.spinnerStatus.adapter = spinnerAdapter

        val currentIndex = statuses.indexOfFirst { it.equals(applicant.status, ignoreCase = true) }
        holder.spinnerStatus.setSelection(if (currentIndex >= 0) currentIndex else 0)

        holder.btnUpdateStatus.setOnClickListener {
            val selectedStatus = holder.spinnerStatus.selectedItem.toString()
            onStatusUpdate(applicant, selectedStatus)
        }
    }

    override fun getItemCount(): Int = applicants.size
}
