package com.example.projectmobile

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class JobDetailActivity : AppCompatActivity() {
    private lateinit var tvJobTitle: TextView
    private lateinit var tvCompanyName: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvJobType: TextView
    private lateinit var tvJobStatus: TextView
    private lateinit var tvPostedDate: TextView
    private lateinit var tvSalary: TextView
    private lateinit var tvDescription: TextView
    private lateinit var btnApply: Button
    private var jobId: Int = -1
    private var userEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_job_detail)

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        toolbar.title = "Detail Lowongan"
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        tvJobTitle = findViewById(R.id.tvJobTitle)
        tvCompanyName = findViewById(R.id.tvCompanyName)
        tvLocation = findViewById(R.id.tvLocation)
        tvJobType = findViewById(R.id.tvJobType)
        tvJobStatus = findViewById(R.id.tvJobStatus)
        tvPostedDate = findViewById(R.id.tvPostedDate)
        tvSalary = findViewById(R.id.tvSalary)
        tvDescription = findViewById(R.id.tvDescription)
        btnApply = findViewById(R.id.btnApply)

        jobId = intent.getIntExtra(EXTRA_JOB_ID, -1)
        userEmail = intent.getStringExtra(EXTRA_USER_EMAIL)

        val job = DummyDataStore.getJobById(jobId)
        if (job == null) {
            Toast.makeText(this, "Lowongan tidak ditemukan.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        bindJob(job)
        updateApplyButton(job)

        btnApply.setOnClickListener {
            val email = userEmail
            if (email.isNullOrBlank()) {
                Toast.makeText(this, "Silakan login ulang untuk melamar.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val profileName = DummyDataStore.getJobSeekerProfile(email)?.name
            when (DummyDataStore.submitApplication(job.id, email, profileName)) {
                ApplicationSubmissionResult.SUCCESS -> {
                    Toast.makeText(this, "Lamaran tersimpan dengan status Submitted.", Toast.LENGTH_SHORT).show()
                    updateApplyButton(job, alreadyApplied = true)
                }
                ApplicationSubmissionResult.DUPLICATE -> {
                    Toast.makeText(this, "Anda sudah melamar lowongan ini.", Toast.LENGTH_SHORT).show()
                    updateApplyButton(job, alreadyApplied = true)
                }
                ApplicationSubmissionResult.JOB_INACTIVE -> {
                    Toast.makeText(this, "Lowongan tidak aktif.", Toast.LENGTH_SHORT).show()
                    updateApplyButton(job, alreadyApplied = true)
                }
                ApplicationSubmissionResult.JOB_NOT_FOUND -> {
                    Toast.makeText(this, "Lowongan tidak ditemukan.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun bindJob(job: Job) {
        tvJobTitle.text = job.title
        tvCompanyName.text = job.company
        tvLocation.text = "Lokasi: ${job.location}"
        tvJobType.text = "Tipe: ${job.type}"
        tvJobStatus.text = "Status: ${job.status.displayName}"
        tvPostedDate.text = "Diposting: ${job.postedDate}"
        tvSalary.text = "Gaji: ${job.salaryRange()}"
        tvDescription.text = job.description
    }

    private fun updateApplyButton(job: Job, alreadyApplied: Boolean = userEmail?.let { DummyDataStore.hasUserApplied(job.id, it) } == true) {
        val isEnabled = job.status == JobStatus.ACTIVE && !alreadyApplied
        btnApply.isEnabled = isEnabled
        btnApply.text = when {
            job.status == JobStatus.INACTIVE -> "Lowongan Tidak Aktif"
            alreadyApplied -> "Sudah Dilamar"
            else -> "Lamar Sekarang"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_JOB_ID = "extra_job_id"
        const val EXTRA_USER_EMAIL = "extra_user_email"
    }
}
