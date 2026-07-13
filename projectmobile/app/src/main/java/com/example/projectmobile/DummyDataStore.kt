package com.example.projectmobile

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DummyDataStore {
    private val jobs = mutableListOf<Job>()
    private val applications = mutableListOf<JobApplication>()
    private val jobSeekerProfiles = mutableMapOf<String, JobSeekerProfile>()
    private val bookmarksByUser = mutableMapOf<String, MutableSet<Int>>()

    private var jobIdCounter = 1
    private var applicationIdCounter = 1

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    init {
        seedJobs()
        seedApplications()
    }

    fun getJobs(includeInactive: Boolean = true): List<Job> {
        val source = if (includeInactive) {
            jobs
        } else {
            jobs.filter { it.status == JobStatus.ACTIVE }
        }
        return source.sortedByDescending { it.id }
    }

    fun getActiveJobs(): List<Job> = getJobs(includeInactive = false)

    fun getJobById(jobId: Int): Job? = jobs.firstOrNull { it.id == jobId }

    fun addJob(
        title: String,
        company: String,
        location: String,
        type: String,
        minSalary: Long,
        maxSalary: Long,
        description: String,
        status: JobStatus
    ): Job {
        val job = Job(
            id = jobIdCounter++,
            title = title,
            company = company,
            location = location,
            type = type,
            minSalary = minSalary,
            maxSalary = maxSalary,
            description = description,
            postedDate = currentDate(),
            status = status
        )
        jobs.add(0, job)
        return job
    }

    fun updateJob(
        jobId: Int,
        title: String,
        company: String,
        location: String,
        type: String,
        minSalary: Long,
        maxSalary: Long,
        description: String,
        status: JobStatus
    ): Job? {
        val index = jobs.indexOfFirst { it.id == jobId }
        if (index == -1) return null
        val existing = jobs[index]
        val updated = existing.copy(
            title = title,
            company = company,
            location = location,
            type = type,
            minSalary = minSalary,
            maxSalary = maxSalary,
            description = description,
            status = status
        )
        jobs[index] = updated
        return updated
    }

    fun deleteJob(jobId: Int) {
        jobs.removeAll { it.id == jobId }
        applications.removeAll { it.jobId == jobId }
    }

    fun getApplicationsForJob(jobId: Int): List<JobApplication> {
        return applications
            .filter { it.jobId == jobId }
            .sortedByDescending { it.id }
    }

    fun hasUserApplied(jobId: Int, applicantEmail: String): Boolean {
        return applications.any {
            it.jobId == jobId && it.applicantEmail.equals(applicantEmail, ignoreCase = true)
        }
    }

    fun submitApplication(jobId: Int, applicantEmail: String, applicantName: String? = null): ApplicationSubmissionResult {
        val job = getJobById(jobId) ?: return ApplicationSubmissionResult.JOB_NOT_FOUND
        if (job.status == JobStatus.INACTIVE) return ApplicationSubmissionResult.JOB_INACTIVE
        if (hasUserApplied(jobId, applicantEmail)) return ApplicationSubmissionResult.DUPLICATE

        val name = when {
            !applicantName.isNullOrBlank() -> applicantName
            jobSeekerProfiles[applicantEmail]?.name?.isNotBlank() == true ->
                jobSeekerProfiles[applicantEmail]!!.name
            else -> applicantEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        }

        val application = JobApplication(
            id = applicationIdCounter++,
            jobId = jobId,
            applicantName = name,
            applicantEmail = applicantEmail,
            status = "Submitted",
            appliedDate = currentDate()
        )
        applications.add(0, application)
        return ApplicationSubmissionResult.SUCCESS
    }

    fun updateApplicationStatus(applicationId: Int, newStatus: String) {
        val index = applications.indexOfFirst { it.id == applicationId }
        if (index == -1) return
        val existing = applications[index]
        applications[index] = existing.copy(status = newStatus)
    }

    fun saveJobSeekerProfile(profile: JobSeekerProfile) {
        jobSeekerProfiles[profile.email] = profile
    }

    fun getJobSeekerProfile(email: String): JobSeekerProfile? = jobSeekerProfiles[email]

    fun toggleBookmark(email: String, jobId: Int): Boolean {
        val key = email.lowercase()
        val set = bookmarksByUser.getOrPut(key) { mutableSetOf() }
        return if (set.contains(jobId)) {
            set.remove(jobId)
            false
        } else {
            set.add(jobId)
            true
        }
    }

    fun isBookmarked(email: String?, jobId: Int): Boolean {
        if (email.isNullOrBlank()) return false
        return bookmarksByUser[email.lowercase()]?.contains(jobId) == true
    }

    fun getBookmarkedJobs(email: String?): List<Job> {
        if (email.isNullOrBlank()) return emptyList()
        val ids = bookmarksByUser[email.lowercase()] ?: return emptyList()
        return jobs.filter { ids.contains(it.id) }
    }

    private fun currentDate(): String = dateFormatter.format(Date())

    private fun seedJobs() {
        addJob(
            title = "Android Developer",
            company = "PT Teknologi Nusantara",
            location = "Jakarta",
            type = "Full-time",
            minSalary = 8000000,
            maxSalary = 12000000,
            description = "Bertanggung jawab mengembangkan fitur baru dan meningkatkan performa aplikasi Android.",
            status = JobStatus.ACTIVE
        )
        addJob(
            title = "UI/UX Designer",
            company = "Creative Studio",
            location = "Bandung",
            type = "Full-time",
            minSalary = 6000000,
            maxSalary = 10000000,
            description = "Mendesain pengalaman pengguna yang intuitif untuk aplikasi mobile dan web.",
            status = JobStatus.ACTIVE
        )
        addJob(
            title = "Backend Developer",
            company = "Cloud Services",
            location = "Surabaya",
            type = "Full-time",
            minSalary = 10000000,
            maxSalary = 15000000,
            description = "Membangun layanan backend yang scalable menggunakan Node.js dan Kotlin.",
            status = JobStatus.ACTIVE
        )
        addJob(
            title = "Project Manager",
            company = "Startup XYZ",
            location = "Yogyakarta",
            type = "Full-time",
            minSalary = 9000000,
            maxSalary = 14000000,
            description = "Memimpin tim lintas fungsi dalam pengembangan produk digital.",
            status = JobStatus.INACTIVE
        )
        addJob(
            title = "Data Analyst",
            company = "Insight Lab",
            location = "Jakarta",
            type = "Part-time",
            minSalary = 5000000,
            maxSalary = 8000000,
            description = "Menganalisis data bisnis dan menyediakan rekomendasi berbasis data.",
            status = JobStatus.ACTIVE
        )

        addJob(
            title = "Quality Assurance Engineer",
            company = "Digital Solutions",
            location = "Bandung",
            type = "Freelance",
            minSalary = 4000000,
            maxSalary = 7000000,
            description = "Mengembangkan dan menjalankan test plan untuk memastikan kualitas aplikasi mobile.",
            status = JobStatus.ACTIVE
        )

        addJob(
            title = "Marketing Specialist",
            company = "Growth Marketing",
            location = "Surabaya",
            type = "Part-time",
            minSalary = 4500000,
            maxSalary = 7500000,
            description = "Menjalankan kampanye digital dan analisis performa pemasaran.",
            status = JobStatus.ACTIVE
        )
    }

    private fun seedApplications() {
        if (jobs.isEmpty()) return
        val firstJobId = jobs.first().id
        applications.add(
            JobApplication(
                id = applicationIdCounter++,
                jobId = firstJobId,
                applicantName = "Andi Pratama",
                applicantEmail = "andi@example.com",
                status = "Reviewed",
                appliedDate = currentDate()
            )
        )
        applications.add(
            JobApplication(
                id = applicationIdCounter++,
                jobId = firstJobId,
                applicantName = "Siti Rahma",
                applicantEmail = "siti@example.com",
                status = "Submitted",
                appliedDate = currentDate()
            )
        )
    }
}

enum class ApplicationSubmissionResult {
    SUCCESS,
    DUPLICATE,
    JOB_NOT_FOUND,
    JOB_INACTIVE
}

