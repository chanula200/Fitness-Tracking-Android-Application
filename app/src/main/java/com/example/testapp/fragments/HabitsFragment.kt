package com.example.testapp.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testapp.R
import com.example.testapp.adapters.HabitsAdapter
import com.example.testapp.databinding.FragmentHabitsBinding
import com.example.testapp.model.Habit
import com.example.testapp.viewmodel.WellnessViewModel
import java.text.SimpleDateFormat
import java.util.*

class HabitsFragment : Fragment() {
    
    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: WellnessViewModel
    private lateinit var habitsAdapter: HabitsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupRecyclerView()
        setupClickListeners()
        observeData()
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(requireActivity())[WellnessViewModel::class.java]
    }
    
    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(
            onToggleCompletion = { habit ->
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                viewModel.toggleHabitCompletion(habit.id, today)
            },
            onEditHabit = { habit ->
                showEditHabitDialog(habit)
            },
            onDeleteHabit = { habit ->
                showDeleteHabitDialog(habit)
            }
        )
        
        binding.habitsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }
    
    private fun observeData() {
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            habitsAdapter.submitList(habits)
            binding.emptyStateText.visibility = if (habits.isEmpty()) View.VISIBLE else View.GONE
        }
    }
    
    private fun showAddHabitDialog() {
        val context = requireContext()
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        
        // Get references to the input fields
        val etHabitName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etHabitName)
        val etHabitDescription = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etHabitDescription)
        val etTargetCount = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etTargetCount)
        val etUnit = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etUnit)
        
        // Set up emoji selection
        var selectedEmoji = "💧" // Default emoji
        val emojiButtons = listOf(
            dialogView.findViewById<TextView>(R.id.btnEmoji1),
            dialogView.findViewById<TextView>(R.id.btnEmoji2),
            dialogView.findViewById<TextView>(R.id.btnEmoji3),
            dialogView.findViewById<TextView>(R.id.btnEmoji4),
            dialogView.findViewById<TextView>(R.id.btnEmoji5)
        )
        
        val emojis = listOf("💧", "🏃", "🧘", "📚", "🍎")
        
        emojiButtons.forEachIndexed { index: Int, button: TextView ->
            button.setOnClickListener {
                selectedEmoji = emojis[index]
                // Visual feedback - could add highlighting
            }
        }
        
        AlertDialog.Builder(context)
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val description = etHabitDescription.text.toString().trim()
                val targetCount = etTargetCount.text.toString().toIntOrNull() ?: 1
                val unit = etUnit.text.toString().trim()
                
                if (name.isNotEmpty()) {
                    val habit = com.example.testapp.model.Habit(
                        name = name,
                        description = description,
                        targetCount = targetCount,
                        unit = unit,
                        emoji = selectedEmoji
                    )
                    
                    viewModel.addHabit(habit)
                    Toast.makeText(context, "Habit added!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showEditHabitDialog(habit: Habit) {
        val context = requireContext()
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        
        // Get references to the input fields
        val etHabitName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etHabitName)
        val etHabitDescription = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etHabitDescription)
        val etTargetCount = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etTargetCount)
        val etUnit = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etUnit)
        
        // Pre-fill the fields with existing habit data
        etHabitName.setText(habit.name)
        etHabitDescription.setText(habit.description)
        etTargetCount.setText(habit.targetCount.toString())
        etUnit.setText(habit.unit)
        
        // Set up emoji selection
        var selectedEmoji = habit.emoji
        val emojiButtons = listOf(
            dialogView.findViewById<TextView>(R.id.btnEmoji1),
            dialogView.findViewById<TextView>(R.id.btnEmoji2),
            dialogView.findViewById<TextView>(R.id.btnEmoji3),
            dialogView.findViewById<TextView>(R.id.btnEmoji4),
            dialogView.findViewById<TextView>(R.id.btnEmoji5)
        )
        
        val emojis = listOf("💧", "🏃", "🧘", "📚", "🍎")
        
        emojiButtons.forEachIndexed { index: Int, button: TextView ->
            button.setOnClickListener {
                selectedEmoji = emojis[index]
            }
        }
        
        AlertDialog.Builder(context)
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val description = etHabitDescription.text.toString().trim()
                val targetCount = etTargetCount.text.toString().toIntOrNull() ?: 1
                val unit = etUnit.text.toString().trim()
                
                if (name.isNotEmpty()) {
                    val updatedHabit = habit.copy(
                        name = name,
                        description = description,
                        targetCount = targetCount,
                        unit = unit,
                        emoji = selectedEmoji
                    )
                    
                    viewModel.updateHabit(updatedHabit)
                    Toast.makeText(context, "Habit updated!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showDeleteHabitDialog(habit: Habit) {
        val context = requireContext()
        AlertDialog.Builder(context)
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteHabit(habit.id)
                Toast.makeText(context, "Habit deleted!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
