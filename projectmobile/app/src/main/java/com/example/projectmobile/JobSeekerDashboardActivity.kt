package com.example.projectmobile

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.AdapterView
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class JobSeekerDashboardActivity : AppCompatActivity() {
    private lateinit var etSearchJob: EditText
    private lateinit var spinnerJobType: Spinner
    private lateinit var etMinSalaryFilter: EditText
    private lateinit var etMaxSalaryFilter: EditText
    private lateinit var rvJobList: RecyclerView
    private lateinit var btnProfile: ImageButton
    private lateinit var btnBookmark: ImageButton
    private lateinit var btnBack: ImageButton
    private lateinit var jobAdapter: JobAdapter
    private var allJobs: List<Job> = emptyList()
    private var userEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_job_seeker_dashboard)

        userEmail = intent.getStringExtra("email")

        etSearchJob = findViewById(R.id.etSearchJob)
        spinnerJobType = findViewById(R.id.spinnerJobType)
        etMinSalaryFilter = findViewById(R.id.etMinSalaryFilter)
        etMaxSalaryFilter = findViewById(R.id.etMaxSalaryFilter)
        rvJobList = findViewById(R.id.rvJobList)
        btnProfile = findViewById(R.id.btnProfile)
        btnBookmark = findViewById(R.id.btnBookmark)
        btnBack = findViewById(R.id.btnBack)

        rvJobList.layoutManager = LinearLayoutManager(this)
        jobAdapter = JobAdapter(
            onItemClick = { job ->
            val intent = Intent(this, JobDetailActivity::class.java)
            intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, job.id)
            userEmail?.let { intent.putExtra(JobDetailActivity.EXTRA_USER_EMAIL, it) }
            startActivity(intent)
            },
            onBookmarkClick = { job ->
                val email = userEmail
                if (email.isNullOrBlank()) {
                    Toast.makeText(this, "Silakan login untuk menyimpan bookmark.", Toast.LENGTH_SHORT).show()
                } else {
                    val added = DummyDataStore.toggleBookmark(email, job.id)
                    val message = if (added) "Lowongan disimpan." else "Bookmark dihapus."
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    jobAdapter.notifyDataSetChanged()
                }
            },
            bookmarkChecker = { job -> DummyDataStore.isBookmarked(userEmail, job.id) }
        )
        rvJobList.adapter = jobAdapter

        btnProfile.setOnClickListener {
            if (userEmail.isNullOrBlank()) {
                Toast.makeText(this, "Email tidak ditemukan. Silakan login ulang.", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, ProfileJobSeekerActivity::class.java)
                intent.putExtra(ProfileJobSeekerActivity.EXTRA_USER_EMAIL, userEmail)
                startActivity(intent)
            }
        }

        btnBookmark.setOnClickListener {
            val intent = Intent(this, BookmarkActivity::class.java)
            userEmail?.let { intent.putExtra(BookmarkActivity.EXTRA_USER_EMAIL, it) }
            startActivity(intent)
        }

        btnBack.setOnClickListener {
            navigateBackToLogin()
        }

        etSearchJob.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterJobs()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        spinnerJobType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                filterJobs()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val salaryWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterJobs()
            }
        }
        etMinSalaryFilter.addTextChangedListener(salaryWatcher)
        etMaxSalaryFilter.addTextChangedListener(salaryWatcher)

        refreshJobs()
    }

    override fun onResume() {
        super.onResume()
        refreshJobs()
    }

    override fun onBackPressed() {
        navigateBackToLogin()
    }

    private fun navigateBackToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }

    private fun refreshJobs() {
        allJobs = DummyDataStore.getActiveJobs()
        filterJobs()
    }

    private fun filterJobs() {
        val searchQuery = etSearchJob.text.toString().trim().lowercase()
        val selectedType = spinnerJobType.selectedItem?.toString() ?: "Semua"
        val minSalaryFilter = etMinSalaryFilter.text.toString().filter { it.isDigit() }
        val maxSalaryFilter = etMaxSalaryFilter.text.toString().filter { it.isDigit() }
        val minSalary = minSalaryFilter.toLongOrNull()
        val maxSalary = maxSalaryFilter.toLongOrNull()

        val filteredJobs = allJobs.filter { job ->
            val matchesSearch = job.title.lowercase().contains(searchQuery) ||
                    job.company.lowercase().contains(searchQuery) ||
                    job.location.lowercase().contains(searchQuery)
            val matchesType = selectedType == "Semua" || job.type == selectedType
            val matchesMin = minSalary?.let { job.minSalary >= it } ?: true
            val matchesMax = maxSalary?.let { job.maxSalary <= it } ?: true
            val matchesRange = when {
                minSalary != null && maxSalary != null -> job.minSalary >= minSalary && job.maxSalary <= maxSalary
                else -> matchesMin && matchesMax
            }
            matchesSearch && matchesType && matchesRange
        }

        jobAdapter.submitList(filteredJobs)
    }
}
