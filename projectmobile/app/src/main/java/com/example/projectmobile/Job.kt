package com.example.projectmobile

data class Job(
    val id: Int,
    val title: String,
    val company: String,
    val location: String,
    val type: String,
    val minSalary: Long,
    val maxSalary: Long,
    val description: String,
    val postedDate: String,
    val status: JobStatus
) {
    fun salaryRange(): String {
        return "${CurrencyFormatter.format(minSalary)} - ${CurrencyFormatter.format(maxSalary)}"
    }
}

enum class JobStatus(val displayName: String) {
    ACTIVE("Aktif"),
    INACTIVE("Nonaktif");

    companion object {
        fun fromDisplayName(value: String): JobStatus {
            return values().firstOrNull { it.displayName.equals(value, ignoreCase = true) } ?: ACTIVE
        }
    }
}

object CurrencyFormatter {
    private val locale = java.util.Locale("id", "ID")
    private val formatter = java.text.NumberFormat.getCurrencyInstance(locale).apply {
        maximumFractionDigits = 0
    }

    fun format(value: Long): String = formatter.format(value)
}

