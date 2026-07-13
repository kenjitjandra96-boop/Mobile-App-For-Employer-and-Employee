package com.example.projectmobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EmployerJobAdapter(
    private val onViewApplicantsClick: (Job) -> Unit,
    private val onEditClick: (Job) -> Unit,
    private val onDeleteClick: (Job) -> Unit
) : RecyclerView.Adapter<EmployerJobAdapter.EmployerJobViewHolder>() {

    private val jobList = mutableListOf<Job>()

    fun submitList(newJobs: List<Job>) {
        jobList.clear()
        jobList.addAll(newJobs)
        notifyDataSetChanged()
    }

    class EmployerJobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvJobTitle: TextView = itemView.findViewById(R.id.tvJobTitle)
        val tvJobType: TextView = itemView.findViewById(R.id.tvJobType)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvSalary: TextView = itemView.findViewById(R.id.tvSalary)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvPostedDate: TextView = itemView.findViewById(R.id.tvPostedDate)
        val btnViewApplicants: Button = itemView.findViewById(R.id.btnViewApplicants)
        val btnEditJob: Button = itemView.findViewById(R.id.btnEditJob)
        val btnDeleteJob: Button = itemView.findViewById(R.id.btnDeleteJob)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployerJobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employer_job, parent, false)
        return EmployerJobViewHolder(view)
    }

    override fun onBindViewHolder(holder: EmployerJobViewHolder, position: Int) {
        val job = jobList[position]
        
        holder.tvJobTitle.text = job.title
        holder.tvJobType.text = job.type
        holder.tvLocation.text = "Lokasi: ${job.location}"
        holder.tvSalary.text = "Gaji: ${job.salaryRange()}"
        holder.tvStatus.text = "Status: ${job.status.displayName}"
        holder.tvPostedDate.text = "Diposting: ${job.postedDate}"

        holder.btnViewApplicants.setOnClickListener {
            onViewApplicantsClick(job)
        }

        holder.btnEditJob.setOnClickListener {
            onEditClick(job)
        }

        holder.btnDeleteJob.setOnClickListener {
            onDeleteClick(job)
        }
    }

    override fun getItemCount(): Int = jobList.size
}

