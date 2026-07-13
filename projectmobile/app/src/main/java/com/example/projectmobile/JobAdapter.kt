package com.example.projectmobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class JobAdapter(
    private val onItemClick: (Job) -> Unit,
    private val onBookmarkClick: ((Job) -> Unit)? = null,
    private val bookmarkChecker: ((Job) -> Boolean)? = null
) : RecyclerView.Adapter<JobAdapter.JobViewHolder>() {

    private val jobList = mutableListOf<Job>()

    fun submitList(newJobs: List<Job>) {
        jobList.clear()
        jobList.addAll(newJobs)
        notifyDataSetChanged()
    }

    class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvJobTitle: TextView = itemView.findViewById(R.id.tvJobTitle)
        val tvCompany: TextView = itemView.findViewById(R.id.tvCompany)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvJobType: TextView = itemView.findViewById(R.id.tvJobType)
        val tvSalary: TextView = itemView.findViewById(R.id.tvSalary)
        val tvPostedDate: TextView = itemView.findViewById(R.id.tvPostedDate)
        val ivBookmark: ImageView = itemView.findViewById(R.id.ivBookmark)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_job, parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = jobList[position]
        
        holder.tvJobTitle.text = job.title
        holder.tvCompany.text = job.company
        holder.tvLocation.text = job.location
        holder.tvJobType.text = job.type
        holder.tvSalary.text = job.salaryRange()
        holder.tvPostedDate.text = "Diposting: ${job.postedDate}"

        val isBookmarked = bookmarkChecker?.invoke(job) ?: false
        val bookmarkIcon = if (isBookmarked) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
        holder.ivBookmark.setImageResource(bookmarkIcon)
        val tintColor = if (isBookmarked)
            ContextCompat.getColor(holder.itemView.context, R.color.bookmark_active)
        else
            ContextCompat.getColor(holder.itemView.context, R.color.bookmark_inactive)
        holder.ivBookmark.setColorFilter(tintColor)

        holder.itemView.setOnClickListener {
            onItemClick(job)
        }

        holder.ivBookmark.setOnClickListener {
            onBookmarkClick?.invoke(job)
            val position = holder.bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION) {
                notifyItemChanged(position)
            }
        }
    }

    override fun getItemCount(): Int = jobList.size
}

