package com.example.testapp.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.testapp.databinding.ItemHabitBinding
import com.example.testapp.model.Habit
import java.text.SimpleDateFormat
import java.util.*

class HabitsAdapter(
    private val onToggleCompletion: (Habit) -> Unit,
    private val onEditHabit: (Habit) -> Unit,
    private val onDeleteHabit: (Habit) -> Unit
) : ListAdapter<Habit, HabitsAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HabitViewHolder(private val binding: ItemHabitBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(habit: Habit) {
            binding.habitEmoji.text = habit.emoji
            binding.habitName.text = habit.name
            binding.habitDescription.text = habit.description
            
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val isCompleted = habit.isCompletedForDate(today)
            
            binding.btnToggleCompletion.text = if (isCompleted) "Mark Incomplete" else "Mark Complete"
            binding.habitProgress.text = "${if (isCompleted) 1 else 0}/${habit.targetCount}"
            binding.habitProgressBar.progress = if (isCompleted) 100 else 0
            
            binding.btnToggleCompletion.setOnClickListener {
                onToggleCompletion(habit)
            }
            
            binding.btnEditHabit.setOnClickListener {
                onEditHabit(habit)
            }
            
            binding.btnDeleteHabit.setOnClickListener {
                onDeleteHabit(habit)
            }
        }
    }

    class HabitDiffCallback : DiffUtil.ItemCallback<Habit>() {
        override fun areItemsTheSame(oldItem: Habit, newItem: Habit): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Habit, newItem: Habit): Boolean {
            return oldItem == newItem
        }
    }
}
