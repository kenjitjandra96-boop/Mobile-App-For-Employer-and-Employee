package com.example.projectmobile

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class BookmarkActivity : AppCompatActivity() {

    private lateinit var rvBookmarks: RecyclerView
    private lateinit var bookmarkAdapter: JobAdapter
    private var userEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bookmark)

        userEmail = intent.getStringExtra(EXTRA_USER_EMAIL)

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        toolbar.title = "Bookmark Saya"
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        rvBookmarks = findViewById(R.id.rvBookmarks)
        rvBookmarks.layoutManager = LinearLayoutManager(this)

        bookmarkAdapter = JobAdapter(
            onItemClick = { job ->
                val intent = Intent(this, JobDetailActivity::class.java)
                intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, job.id)
                userEmail?.let { intent.putExtra(JobDetailActivity.EXTRA_USER_EMAIL, it) }
                startActivity(intent)
            },
            onBookmarkClick = { job ->
                val email = userEmail
                if (!email.isNullOrBlank()) {
                    DummyDataStore.toggleBookmark(email, job.id)
                    refreshBookmarks()
                }
            },
            bookmarkChecker = { job -> DummyDataStore.isBookmarked(userEmail, job.id) }
        )
        rvBookmarks.adapter = bookmarkAdapter

        refreshBookmarks()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onResume() {
        super.onResume()
        refreshBookmarks()
    }

    private fun refreshBookmarks() {
        val bookmarkedJobs = DummyDataStore.getBookmarkedJobs(userEmail)
        bookmarkAdapter.submitList(bookmarkedJobs)
    }

    companion object {
        const val EXTRA_USER_EMAIL = "extra_user_email"
    }
}