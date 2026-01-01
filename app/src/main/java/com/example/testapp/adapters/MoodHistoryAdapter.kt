package com.example.testapp.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.testapp.databinding.ItemMoodHistoryBinding
import com.example.testapp.model.MoodEntry

class MoodHistoryAdapter : ListAdapter<MoodEntry, MoodHistoryAdapter.MoodHistoryViewHolder>(MoodHistoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodHistoryViewHolder {
        val binding = ItemMoodHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MoodHistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodHistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MoodHistoryViewHolder(private val binding: ItemMoodHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(mood: MoodEntry) {
            binding.moodEmoji.text = mood.emoji
            binding.moodDate.text = mood.getFormattedDate()
            binding.moodTime.text = mood.getFormattedTime()
            binding.moodNote.text = mood.note.ifEmpty { "No note" }
        }
    }

    class MoodHistoryDiffCallback : DiffUtil.ItemCallback<MoodEntry>() {
        override fun areItemsTheSame(oldItem: MoodEntry, newItem: MoodEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MoodEntry, newItem: MoodEntry): Boolean {
            return oldItem == newItem
        }
    }
}
