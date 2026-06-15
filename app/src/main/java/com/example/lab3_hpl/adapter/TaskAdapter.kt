package com.example.lab3_hpl.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lab3_hpl.databinding.ItemTaskBinding
import com.example.lab3_hpl.model.Task

class TaskAdapter(
    private var tasks: List<Task>,
    private val onCheck: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        with(holder.binding) {
            titleTv.text = task.title
            completeCb.isChecked = task.isCompleted
            completeCb.setOnClickListener { onCheck(task) }
            deleteBtn.setOnClickListener { onDelete(task) }
            root.setOnClickListener { onClick(task) }
        }
    }

    override fun getItemCount() = tasks.size

    fun updateList(newList: List<Task>) {
        tasks = newList
        notifyDataSetChanged()
    }
}
