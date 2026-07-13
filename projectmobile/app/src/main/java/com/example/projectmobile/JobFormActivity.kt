package com.example.projectmobile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class JobFormActivity : AppCompatActivity() {
    private lateinit var etJobTitle: EditText
    private lateinit var etCompanyName: EditText
    private lateinit var etLocation: EditText
    private lateinit var spinnerJobType: Spinner
    private lateinit var spinnerStatus: Spinner
    private lateinit var etMinSalary: EditText
    private lateinit var etMaxSalary: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnSave: Button
    private var editingJobId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_job_form)

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        etJobTitle = findViewById(R.id.etJobTitle)
        etCompanyName = findViewById(R.id.etCompanyName)
        etLocation = findViewById(R.id.etLocation)
        spinnerJobType = findViewById(R.id.spinnerJobType)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        etMinSalary = findViewById(R.id.etMinSalary)
        etMaxSalary = findViewById(R.id.etMaxSalary)
        etDescription = findViewById(R.id.etDescription)
        btnSave = findViewById(R.id.btnSave)

        editingJobId = intent.getIntExtra(EXTRA_JOB_ID, -1).takeIf { it != -1 }

        if (editingJobId != null) {
            toolbar.title = "Edit Lowongan"
            btnSave.text = "Perbarui"
            populateExistingData(editingJobId!!)
        } else {
            toolbar.title = "Tambah Lowongan"
        }

        btnSave.setOnClickListener {
            handleSaveJob()
        }
    }

    private fun populateExistingData(jobId: Int) {
        val job = DummyDataStore.getJobById(jobId) ?: return
        etJobTitle.setText(job.title)
        etCompanyName.setText(job.company)
        etLocation.setText(job.location)
        etMinSalary.setText(job.minSalary.toString())
        etMaxSalary.setText(job.maxSalary.toString())
        etDescription.setText(job.description)

        val jobTypes = resources.getStringArray(R.array.job_types_form)
        val jobTypeIndex = jobTypes.indexOf(job.type)
        if (jobTypeIndex >= 0) spinnerJobType.setSelection(jobTypeIndex)

        val statuses = resources.getStringArray(R.array.job_statuses)
        val statusIndex = statuses.indexOf(job.status.displayName)
        if (statusIndex >= 0) spinnerStatus.setSelection(statusIndex)
    }

    private fun handleSaveJob() {
        val jobTitle = etJobTitle.text.toString().trim()
        val companyName = etCompanyName.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val jobType = spinnerJobType.selectedItem.toString()
        val minSalaryText = etMinSalary.text.toString().trim()
        val maxSalaryText = etMaxSalary.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val statusSelection = spinnerStatus.selectedItem.toString()

        if (jobTitle.isEmpty()) {
            etJobTitle.error = "Judul tidak boleh kosong"
            etJobTitle.requestFocus()
            return
        }

        if (companyName.isEmpty()) {
            etCompanyName.error = "Nama perusahaan tidak boleh kosong"
            etCompanyName.requestFocus()
            return
        }

        if (location.isEmpty()) {
            etLocation.error = "Lokasi tidak boleh kosong"
            etLocation.requestFocus()
            return
        }

        if (minSalaryText.isEmpty()) {
            etMinSalary.error = "Gaji minimum tidak boleh kosong"
            etMinSalary.requestFocus()
            return
        }

        if (maxSalaryText.isEmpty()) {
            etMaxSalary.error = "Gaji maksimum tidak boleh kosong"
            etMaxSalary.requestFocus()
            return
        }

        if (description.isEmpty()) {
            etDescription.error = "Deskripsi tidak boleh kosong"
            etDescription.requestFocus()
            return
        }

        val minSalary: Long
        val maxSalary: Long
        try {
            minSalary = minSalaryText.toLong()
            maxSalary = maxSalaryText.toLong()
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Format gaji tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        if (minSalary > maxSalary) {
            etMaxSalary.error = "Gaji maksimum harus lebih besar dari gaji minimum"
            etMaxSalary.requestFocus()
            return
        }

        val status = JobStatus.fromDisplayName(statusSelection)

        if (editingJobId == null) {
            DummyDataStore.addJob(
                title = jobTitle,
                company = companyName,
                location = location,
                type = jobType,
                minSalary = minSalary,
                maxSalary = maxSalary,
                description = description,
                status = status
            )
            Toast.makeText(this, "Lowongan ditambahkan.", Toast.LENGTH_SHORT).show()
        } else {
            DummyDataStore.updateJob(
                jobId = editingJobId!!,
                title = jobTitle,
                company = companyName,
                location = location,
                type = jobType,
                minSalary = minSalary,
                maxSalary = maxSalary,
                description = description,
                status = status
            )
            Toast.makeText(this, "Lowongan diperbarui.", Toast.LENGTH_SHORT).show()
        }

        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_JOB_ID = "extra_job_id"
    }
}

