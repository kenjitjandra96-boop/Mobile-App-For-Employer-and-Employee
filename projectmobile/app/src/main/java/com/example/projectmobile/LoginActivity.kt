package com.example.projectmobile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class LoginActivity : AppCompatActivity() {
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var spinnerRole: Spinner
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideStatusBar()
        setContentView(R.layout.activity_login)

        // Inisialisasi komponen
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        spinnerRole = findViewById(R.id.spinnerRole)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)

        tvRegister.text = HtmlCompat.fromHtml(
            getString(R.string.login_no_account),
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )

        // Handle klik tombol login
        btnLogin.setOnClickListener {
            handleLogin()
        }

        // Handle klik text view registrasi
        tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun handleLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val selectedRole = spinnerRole.selectedItem.toString()

        // Validasi input
        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password tidak boleh kosong"
            etPassword.requestFocus()
            return
        }

        // Untuk demo, kita tidak cek format email terlalu ketat
        // (cukup tidak kosong), agar mudah masuk ke dashboard

        // Simulasi login (selalu sukses)
        // Di aplikasi nyata, ini akan memanggil API untuk autentikasi
        performLogin(email, password, selectedRole)
    }

    private fun performLogin(email: String, password: String, role: String) {
        // TODO: Implementasi autentikasi dengan backend/API
        // Untuk sekarang, simulasi login sukses
        
        Toast.makeText(this, "Login berhasil sebagai $role", Toast.LENGTH_SHORT).show()

        // Navigasi berdasarkan peran
        when (role) {
            "Job Seeker" -> {
                val intent = Intent(this, JobSeekerDashboardActivity::class.java)
                intent.putExtra("email", email)
                intent.putExtra("role", role)
                startActivity(intent)
                finish()
            }
            "Employer" -> {
                val intent = Intent(this, EmployerDashboardActivity::class.java)
                intent.putExtra("email", email)
                intent.putExtra("role", role)
                startActivity(intent)
                finish()
            }
            else -> {
                Toast.makeText(this, "Peran tidak valid", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hideStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
