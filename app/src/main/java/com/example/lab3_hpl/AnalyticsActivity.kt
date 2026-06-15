package com.example.lab3_hpl

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.lab3_hpl.databinding.ActivityAnalyticsBinding
import com.example.lab3_hpl.repository.TaskRepository

/**
 * Level 4 – analytics & reporting screen.
 *   • Displays key counters: total, done, pending, high-priority, overdue, % completion.
 *   • "Share report" button opens the system email chooser (Intent.ACTION_SEND).
 */

class AnalyticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnalyticsBinding
    private lateinit var repo: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnalyticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = TaskRepository.getInstance(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.analytics)

        val total      = repo.getAllTasks().size
        val completed  = repo.getCompletedCount()
        val pending    = repo.getPendingCount()
        val highPrio   = repo.getHighPriorityCount()
        val overdue    = repo.getOverdueCount()
        val rate       = repo.getCompletionRate()

        with(binding) {
            totalTasksTv.text       = "${getString(R.string.stat_total)}: $total"
            completedTasksTv.text   = "✅ ${getString(R.string.stat_completed)}: $completed"
            pendingTasksTv.text     = "⏳ ${getString(R.string.stat_pending)}: $pending"
            highPriorityTv.text     = "🔴 ${getString(R.string.stat_high)}: $highPrio"
            overdueTasksTv.text     = "⚠ ${getString(R.string.stat_overdue)}: $overdue"
            completionRateTv.text   = "📊 ${getString(R.string.stat_rate)}: $rate%"

            // Level 4 – share analytics via email
            shareEmailBtn.setOnClickListener { shareReport(total, completed, pending, overdue, rate) }
        }
    }

    private fun shareReport(
        total: Int, completed: Int, pending: Int, overdue: Int, rate: Int
    ) {
        val body = buildString {
            appendLine(getString(R.string.report_header))
            appendLine("=".repeat(30))
            appendLine("${getString(R.string.stat_total)}: $total")
            appendLine("${getString(R.string.stat_completed)}: $completed")
            appendLine("${getString(R.string.stat_pending)}: $pending")
            appendLine("${getString(R.string.stat_overdue)}: $overdue")
            appendLine("${getString(R.string.stat_rate)}: $rate%")
        }
        startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "message/rfc822"
                    putExtra(Intent.EXTRA_SUBJECT, getString(R.string.report_subject))
                    putExtra(Intent.EXTRA_TEXT, body)
                },
                getString(R.string.share_via)
            )
        )
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
