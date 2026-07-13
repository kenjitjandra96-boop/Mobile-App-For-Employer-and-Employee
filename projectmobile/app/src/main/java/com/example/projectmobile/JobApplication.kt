package com.example.projectmobile

data class JobApplication(
    val id: Int,
    val jobId: Int,
    val applicantName: String,
    val applicantEmail: String,
    var status: String,
    val appliedDate: String
)

