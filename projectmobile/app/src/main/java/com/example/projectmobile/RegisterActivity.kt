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
import com.google.android.material.appbar.MaterialToolbar

class RegisterActivity : AppCompatActivity() {
    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var spinnerRole: Spinner
    private lateinit var btnRegister: Button
    private lateinit var tvLoginHere: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        toolbar.title = "Registrasi"
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // Inisialisasi komponen
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        spinnerRole = findViewById(R.id.spinnerRole)
        btnRegister = findViewById(R.id.btnRegister)
        tvLoginHere = findViewById(R.id.tvLoginHere)

        tvLoginHere.text = HtmlCompat.fromHtml(
            getString(R.string.register_have_account),
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )
        tvLoginHere.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // Handle klik tombol daftar
        btnRegister.setOnClickListener {
            handleRegister()
        }
    }

    private fun handleRegister() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val selectedRole = spinnerRole.selectedItem.toString()

        // Validasi input
        if (fullName.isEmpty()) {
            etFullName.error = "Nama tidak boleh kosong"
            etFullName.requestFocus()
            return
        }

        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            etEmail.requestFocus()
            return
        }

        // Validasi email format sederhana
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Format email tidak valid"
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password tidak boleh kosong"
            etPassword.requestFocus()
            return
        }

        // Validasi panjang password minimal
        if (password.length < 6) {
            etPassword.error = "Password minimal 6 karakter"
            etPassword.requestFocus()
            return
        }

        // Simulasi registrasi (untuk demo, tidak menyimpan data)
        performRegister(fullName, email, password, selectedRole)
    }

    private fun performRegister(fullName: String, email: String, password: String, role: String) {
        // TODO: Implementasi penyimpanan data ke backend/API
        // Untuk sekarang, hanya simulasi registrasi sukses
        
        // Tampilkan Toast "Registrasi berhasil"
        Toast.makeText(this, "Registrasi berhasil", Toast.LENGTH_SHORT).show()

        // Kembali ke halaman Login
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}


