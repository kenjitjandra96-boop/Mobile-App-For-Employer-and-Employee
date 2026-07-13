package com.example.projectmobile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

class EmployerDashboardActivity : AppCompatActivity() {
    private lateinit var rvJobList: RecyclerView
    private lateinit var employerJobAdapter: EmployerJobAdapter
    private lateinit var fabTooltip: View
    private val prefs by lazy { getSharedPreferences(PREFS_NAME, MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employer_dashboard)

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        toolbar.title = "Dashboard Employer"
        toolbar.setNavigationOnClickListener { navigateBackToLogin() }

        rvJobList = findViewById(R.id.rvJobList)
        val fabAdd: FloatingActionButton = findViewById(R.id.fabAdd)
        fabTooltip = findViewById(R.id.tvFabTooltip)
        showTooltipIfNeeded()

        rvJobList.layoutManager = LinearLayoutManager(this)
        employerJobAdapter = EmployerJobAdapter(
            onViewApplicantsClick = { job -> openApplicants(job) },
            onEditClick = { job -> openJobForm(job.id) },
            onDeleteClick = { job -> confirmDelete(job) }
        )
        rvJobList.adapter = employerJobAdapter

        fabTooltip.setOnClickListener { dismissTooltip() }

        fabAdd.setOnClickListener {
            dismissTooltip()
            openJobForm(null)
        }

        refreshJobs()
    }

    override fun onResume() {
        super.onResume()
        refreshJobs()
    }

    private fun refreshJobs() {
        val jobs = DummyDataStore.getJobs(includeInactive = true)
        employerJobAdapter.submitList(jobs)
    }

    private fun openJobForm(jobId: Int?) {
        val intent = Intent(this, JobFormActivity::class.java)
        jobId?.let { intent.putExtra(JobFormActivity.EXTRA_JOB_ID, it) }
        startActivity(intent)
    }

    private fun openApplicants(job: Job) {
        val intent = Intent(this, ApplicantsListActivity::class.java)
        intent.putExtra(ApplicantsListActivity.EXTRA_JOB_ID, job.id)
        startActivity(intent)
    }

    override fun onBackPressed() {
        navigateBackToLogin()
    }

    private fun confirmDelete(job: Job) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Lowongan")
            .setMessage("Apakah Anda yakin ingin menghapus \"${job.title}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                DummyDataStore.deleteJob(job.id)
                refreshJobs()
                Toast.makeText(this, "Lowongan dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun navigateBackToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
        finish()
    }

    private fun showTooltipIfNeeded() {
        if (!prefs.getBoolean(PREF_FAB_TOOLTIP_SHOWN, false)) {
            fabTooltip.visibility = View.VISIBLE
            fabTooltip.alpha = 0f
            fabTooltip.animate().alpha(1f).setDuration(250).start()
        } else {
            fabTooltip.visibility = View.GONE
        }
    }

    private fun dismissTooltip() {
        if (fabTooltip.visibility == View.VISIBLE) {
            fabTooltip.animate().alpha(0f).setDuration(150).withEndAction {
                fabTooltip.visibility = View.GONE
            }.start()
        }
        if (!prefs.getBoolean(PREF_FAB_TOOLTIP_SHOWN, false)) {
            prefs.edit().putBoolean(PREF_FAB_TOOLTIP_SHOWN, true).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "employer_dashboard_prefs"
        private const val PREF_FAB_TOOLTIP_SHOWN = "pref_fab_tooltip_shown"
    }
}
