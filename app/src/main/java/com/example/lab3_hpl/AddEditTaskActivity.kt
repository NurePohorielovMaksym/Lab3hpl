package com.example.lab3_hpl

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lab3_hpl.databinding.ActivityAddEditTaskBinding
import com.example.lab3_hpl.model.Priority
import com.example.lab3_hpl.model.Task
import com.example.lab3_hpl.receiver.ReminderReceiver
import com.example.lab3_hpl.repository.TaskRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


/**
 * Level 2 – create or edit a task.
 *   • Title (required), description, priority spinner, date-picker for deadline.
 * Level 3 – if deadline is set, schedules an AlarmManager reminder 1 hour before.
 */
class AddEditTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditTaskBinding
    private lateinit var repo: TaskRepository

    private var editingId: String? = null
    private var selectedDeadline: Long? = null
    private val dateFmt = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repo = TaskRepository.getInstance(this)
        editingId = intent.getStringExtra("task_id")

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title =
            if (editingId != null) getString(R.string.edit_task) else getString(R.string.new_task)

        setupPrioritySpinner()

        // Pre-fill when editing (Level 2)
        editingId?.let { id ->
            repo.getTaskById(id)?.also { task ->
                binding.titleEditText.setText(task.title)
                binding.descriptionEditText.setText(task.description)
                binding.prioritySpinner.setSelection(task.priority.ordinal)
                selectedDeadline = task.deadline
                refreshDeadlineLabel()
            }
        }

        binding.pickDeadlineButton.setOnClickListener { showDatePicker() }
        binding.clearDeadlineButton.setOnClickListener {
            selectedDeadline = null
            refreshDeadlineLabel()
        }

        binding.saveButton.setOnClickListener { saveTask() }
    }

    private fun setupPrioritySpinner() {
        val labels = listOf(
            getString(R.string.priority_low),
            getString(R.string.priority_medium),
            getString(R.string.priority_high)
        )
        binding.prioritySpinner.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        binding.prioritySpinner.setSelection(Priority.MEDIUM.ordinal)

        binding.prioritySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {}
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val selected = Calendar.getInstance().apply {
                    set(year, month, day, 9, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                selectedDeadline = selected
                refreshDeadlineLabel()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply { datePicker.minDate = System.currentTimeMillis() }.show()
    }

    private fun refreshDeadlineLabel() {
        binding.deadlineTextView.text = selectedDeadline
            ?.let { "📅 ${dateFmt.format(Date(it))}" }
            ?: getString(R.string.no_deadline)
    }

    private fun saveTask() {
        val title = binding.titleEditText.text.toString().trim()
        if (title.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_title, Toast.LENGTH_SHORT).show()
            return
        }

        val priority = Priority.entries[binding.prioritySpinner.selectedItemPosition]

        if (editingId != null) {
            // ── Level 2: update existing ────────────────────────
            val existing = repo.getTaskById(editingId!!) ?: return
            val updated = existing.copy(
                title       = title,
                description = binding.descriptionEditText.text.toString().trim(),
                priority    = priority,
                deadline    = selectedDeadline
            )
            repo.updateTask(updated)
            scheduleReminderIfNeeded(updated)
            Toast.makeText(this, R.string.task_updated, Toast.LENGTH_SHORT).show()
        } else {
            // ── Level 1: create new ────────────────────────────
            val task = Task(
                title       = title,
                description = binding.descriptionEditText.text.toString().trim(),
                priority    = priority,
                deadline    = selectedDeadline
            )
            repo.addTask(task)
            scheduleReminderIfNeeded(task)
            Toast.makeText(this, R.string.task_added, Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    // Level 3 – schedule notification 1 hour before deadline
    private fun scheduleReminderIfNeeded(task: Task) {
        val deadline = task.deadline ?: return
        val triggerAt = deadline - 60 * 60 * 1000L // 1 hour before
        if (triggerAt <= System.currentTimeMillis()) return

        val pendingIntent = buildPendingIntent(task)
        (getSystemService(Context.ALARM_SERVICE) as AlarmManager)
            .set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    private fun buildPendingIntent(task: Task): PendingIntent {
        val intent = Intent(this, ReminderReceiver::class.java).apply {
            putExtra("task_id",    task.id)
            putExtra("task_title", task.title)
        }
        return PendingIntent.getBroadcast(
            this, task.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
