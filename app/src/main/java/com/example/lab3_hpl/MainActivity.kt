package com.example.lab3_hpl

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lab3_hpl.adapter.TaskAdapter
import com.example.lab3_hpl.databinding.ActivityMainBinding
import com.example.lab3_hpl.model.Task
import com.example.lab3_hpl.receiver.ReminderReceiver
import com.example.lab3_hpl.repository.TaskRepository

/**
 * Level 1 – main task list.
 *   • RecyclerView with checkbox + delete per row.
 *   • FAB opens AddEditTaskActivity.
 *   • Tasks are sorted: pending (by priority) → completed.
 *
 * Level 3 – shows current user's name, logout option.
 * Level 4 – menu item for Analytics screen.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repo: TaskRepository
    private lateinit var adapter: TaskAdapter

    // Runtime permission launcher (Android 13+)
    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result ignored; reminders work on older APIs without this */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = TaskRepository.getInstance(this)

        // Guard: must be logged in
        if (repo.currentUser == null) {
            goToLogin()
            return
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "${repo.currentUser?.name} — ${getString(R.string.app_name)}"

        // Level 3 – notification channel + permission
        createNotificationChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        // ── Level 1: RecyclerView ──────────────────────────────
        adapter = TaskAdapter(
            tasks    = emptyList(),
            onCheck  = { task ->
                repo.toggleComplete(task.id)
                refreshList()
            },
            onDelete = { task -> confirmDelete(task) },
            onClick  = { task ->
                startActivity(
                    Intent(this, TaskDetailActivity::class.java)
                        .putExtra("task_id", task.id)
                )
            }
        )
        binding.tasksRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.tasksRecyclerView.adapter = adapter

        // ── FAB – open add form ────────────────────────────────
        binding.fab.setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java))
        }

        // Analytics button
        binding.btnGoAnalytics.setOnClickListener {
            startActivity(Intent(this, AnalyticsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun refreshList() {
        val sorted = repo.getAllTasks().sortedWith(
            compareBy<Task> { it.isCompleted }
                .thenByDescending { it.priority.ordinal }
                .thenBy { it.deadline ?: Long.MAX_VALUE }
        )
        adapter.updateList(sorted)
        binding.emptyTextView.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmDelete(task: Task) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage("\"${task.title}\"?")
            .setPositiveButton(R.string.delete) { _, _ ->
                repo.deleteTask(task.id)
                Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show()
                refreshList()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        // Only admin sees the Analytics option
        menu.findItem(R.id.menu_analytics)?.isVisible = repo.isAdmin()
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.menu_analytics -> {
            startActivity(Intent(this, AnalyticsActivity::class.java))
            true
        }
        R.id.menu_logout -> {
            repo.logout()
            goToLogin()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    // ── Level 3: notification channel ─────────────────────────
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ReminderReceiver.CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = getString(R.string.notif_channel_desc) }
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
