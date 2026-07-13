package com.example.projectmobile

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class ApplicantsListActivity : AppCompatActivity() {
    private lateinit var rvApplicantsList: RecyclerView
    private lateinit var applicantAdapter: ApplicantAdapter
    private lateinit var tvEmptyState: TextView
    private var jobId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_applicants_list)

        jobId = intent.getIntExtra(EXTRA_JOB_ID, -1)
        val job = DummyDataStore.getJobById(jobId)
        if (job == null) {
            Toast.makeText(this, "Lowongan tidak ditemukan.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        toolbar.title = "Daftar Pelamar"
        toolbar.subtitle = job.title
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        rvApplicantsList = findViewById(R.id.rvApplicantsList)
        tvEmptyState = findViewById(R.id.tvEmptyApplicants)
        rvApplicantsList.layoutManager = LinearLayoutManager(this)

        val statuses = resources.getStringArray(R.array.applicant_statuses)
        applicantAdapter = ApplicantAdapter(statuses) { applicant, newStatus ->
            DummyDataStore.updateApplicationStatus(applicant.id, newStatus)
            Toast.makeText(this, "Status pelamar diperbarui.", Toast.LENGTH_SHORT).show()
            refreshApplicants()
        }
        rvApplicantsList.adapter = applicantAdapter

        refreshApplicants()
    }

    private fun refreshApplicants() {
        val applications = DummyDataStore.getApplicationsForJob(jobId)
        applicantAdapter.submitList(applications)
        tvEmptyState.isVisible = applications.isEmpty()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_JOB_ID = "extra_job_id"
    }
}
