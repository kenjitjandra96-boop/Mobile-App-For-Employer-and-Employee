package com.example.projectmobile

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import java.text.NumberFormat
import java.util.Locale

class ProfileJobSeekerActivity : AppCompatActivity() {
    private lateinit var etName: EditText
    private lateinit var etLocation: EditText
    private lateinit var etHeadline: EditText
    private lateinit var etExpectedSalary: EditText
    private lateinit var etCvLink: EditText
    private lateinit var btnUpdateProfile: Button
    private var userEmail: String? = null

    private val localeId = Locale("id", "ID")
    private val currencyFormat = NumberFormat.getCurrencyInstance(localeId).apply {
        maximumFractionDigits = 0
        currency = java.util.Currency.getInstance("IDR")
    }
    private var currentSalaryFormatted = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_jobseeker)

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        toolbar.title = "Profil Saya"
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        etName = findViewById(R.id.etName)
        etLocation = findViewById(R.id.etLocation)
        etHeadline = findViewById(R.id.etHeadline)
        etExpectedSalary = findViewById(R.id.etExpectedSalary)
        etCvLink = findViewById(R.id.etCvLink)
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile)

        etExpectedSalary.addTextChangedListener(currencyTextWatcher)

        userEmail = intent.getStringExtra(EXTRA_USER_EMAIL)
        if (userEmail.isNullOrBlank()) {
            Toast.makeText(this, "Email tidak ditemukan. Silakan login ulang.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        populateExistingProfile(userEmail!!)

        btnUpdateProfile.setOnClickListener {
            handleUpdateProfile()
        }
    }

    private fun populateExistingProfile(email: String) {
        val profile = DummyDataStore.getJobSeekerProfile(email) ?: return
        etName.setText(profile.name)
        etLocation.setText(profile.location)
        etHeadline.setText(profile.headline)
        val formatted = formatCurrency(profile.expectedSalary)
        currentSalaryFormatted = formatted
        etExpectedSalary.setText(formatted)
        etExpectedSalary.setSelection(formatted.length)
        etCvLink.setText(profile.cvLink)
    }

    private fun handleUpdateProfile() {
        val name = etName.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val headline = etHeadline.text.toString().trim()
        val expectedSalary = etExpectedSalary.text.toString().trim()
        val cvLink = etCvLink.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = "Nama tidak boleh kosong"
            etName.requestFocus()
            return
        }

        val profile = JobSeekerProfile(
            email = userEmail ?: return,
            name = name,
            location = location,
            headline = headline,
            expectedSalary = expectedSalary,
            cvLink = cvLink
        )
        DummyDataStore.saveJobSeekerProfile(profile)

        Toast.makeText(this, "Profil diperbarui!", Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private val currencyTextWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(editable: Editable?) {
            val newText = editable?.toString() ?: ""
            if (newText == currentSalaryFormatted) return
            etExpectedSalary.removeTextChangedListener(this)
            val formatted = formatCurrency(newText)
            currentSalaryFormatted = formatted
            etExpectedSalary.setText(formatted)
            etExpectedSalary.setSelection(formatted.length)
            etExpectedSalary.addTextChangedListener(this)
        }
    }

    private fun formatCurrency(value: String?): String {
        val clean = value
            ?.replace("[^\\d]".toRegex(), "")
            ?.trim()
            ?: ""

        if (clean.isEmpty()) return ""

        val parsed = clean.toLong()
        val formatted = currencyFormat.format(parsed)
        return if (formatted.contains("Rp")) {
            formatted.replace("Rp", "Rp ").replace("  ", " ").trim()
        } else {
            "Rp $formatted"
        }
    }

    companion object {
        const val EXTRA_USER_EMAIL = "extra_user_email"
    }
}
