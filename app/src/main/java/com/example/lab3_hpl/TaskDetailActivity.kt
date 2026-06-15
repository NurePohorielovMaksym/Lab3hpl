package com.example.lab3_hpl

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.lab3_hpl.databinding.ActivityTaskDetailBinding
import com.example.lab3_hpl.model.Priority
import com.example.lab3_hpl.repository.TaskRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Level 2 – detailed view of a single task.
 *   • Shows all fields: title, description, priority, status, deadline, created-at.
 *   • Toggle completion, edit, delete.
 *
 * Level 3 – ADMIN can edit/delete any task; USER can only toggle their own.
 */
class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskDetailBinding
    private lateinit var repo: TaskRepository
    private var taskId: String? = null

    private val dateFmt = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val dtFmt   = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo   = TaskRepository.getInstance(this)
        taskId = intent.getStringExtra("task_id")

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.task_detail)

        // Level 3 – role-based UI: regular users cannot edit or delete
        val canModify = repo.isAdmin() ||
                (repo.currentUser?.id == repo.getTaskById(taskId ?: "")?.assignedUserId)

        binding.editButton.visibility   = if (canModify) View.VISIBLE else View.GONE
        binding.deleteButton.visibility = if (canModify) View.VISIBLE else View.GONE

        binding.editButton.setOnClickListener {
            startActivity(
                Intent(this, AddEditTaskActivity::class.java)
                    .putExtra("task_id", taskId)
            )
        }

        binding.deleteButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirm_title)
                .setPositiveButton(R.string.delete) { _, _ ->
                    taskId?.let { repo.deleteTask(it) }
                    Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        binding.toggleCompleteButton.setOnClickListener {
            taskId?.let { repo.toggleComplete(it) }
            loadTask()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTask()
    }

    private fun loadTask() {
        val task = taskId?.let { repo.getTaskById(it) }
        if (task == null) { finish(); return }

        binding.titleTextView.text = task.title

        binding.priorityTextView.text = when (task.priority) {
            Priority.HIGH   -> "🔴 ${getString(R.string.priority_high)}"
            Priority.MEDIUM -> "🟡 ${getString(R.string.priority_medium)}"
            Priority.LOW    -> "🟢 ${getString(R.string.priority_low)}"
        }

        binding.statusTextView.text =
            if (task.isCompleted) "✅ ${getString(R.string.status_done)}"
            else "⏳ ${getString(R.string.status_pending)}"

        binding.descriptionTextView.text =
            task.description.ifEmpty { getString(R.string.no_description) }

        binding.deadlineTextView.text = task.deadline?.let {
            val overdue = !task.isCompleted && it < System.currentTimeMillis()
            if (overdue) "⚠ ${getString(R.string.overdue)}: ${dateFmt.format(Date(it))}"
            else "📅 ${getString(R.string.deadline)}: ${dateFmt.format(Date(it))}"
        } ?: getString(R.string.no_deadline)

        binding.createdAtTextView.text =
            "${getString(R.string.created_at)}: ${dtFmt.format(Date(task.createdAt))}"

        binding.toggleCompleteButton.text =
            if (task.isCompleted) getString(R.string.mark_pending)
            else getString(R.string.mark_done)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
