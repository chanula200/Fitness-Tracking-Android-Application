package com.example.testapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testapp.R
import com.example.testapp.adapters.MoodHistoryAdapter
import com.example.testapp.databinding.FragmentMoodBinding
import com.example.testapp.model.MoodEntry
import com.example.testapp.viewmodel.WellnessViewModel
import java.text.SimpleDateFormat
import java.util.*

class MoodFragment : Fragment() {
    
    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: WellnessViewModel
    private lateinit var moodHistoryAdapter: MoodHistoryAdapter
    private var selectedMood: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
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
        moodHistoryAdapter = MoodHistoryAdapter()
        binding.moodHistoryRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodHistoryAdapter
        }
    }
    
    private fun setupClickListeners() {
        // Mood selection buttons
        binding.btnMood1.setOnClickListener { selectMood("😢") }
        binding.btnMood2.setOnClickListener { selectMood("😕") }
        binding.btnMood3.setOnClickListener { selectMood("😐") }
        binding.btnMood4.setOnClickListener { selectMood("😊") }
        binding.btnMood5.setOnClickListener { selectMood("😄") }
        
        // Add mood button
        binding.btnAddMood.setOnClickListener {
            addMood()
        }
        
        // Filter buttons
        binding.btnFilterToday.setOnClickListener {
            filterMoods("today")
        }
    }
    
    private fun selectMood(mood: String) {
        selectedMood = mood
        binding.btnAddMood.isEnabled = true
        
        // Visual feedback - could add selection highlighting
        Toast.makeText(context, "Selected: $mood", Toast.LENGTH_SHORT).show()
    }
    
    private fun addMood() {
        if (selectedMood.isEmpty()) {
            Toast.makeText(context, "Please select a mood first", Toast.LENGTH_SHORT).show()
            return
        }
        
        val note = binding.etMoodNote.text.toString().trim()
        val moodEntry = MoodEntry(
            emoji = selectedMood,
            note = note
        )
        
        viewModel.addMood(moodEntry)
        
        // Reset form
        val currentMood = selectedMood
        selectedMood = ""
        binding.etMoodNote.text?.clear()
        binding.btnAddMood.isEnabled = false
        
        Toast.makeText(context, "Mood logged! $currentMood", Toast.LENGTH_SHORT).show()
    }
    
    private fun filterMoods(period: String) {
        // Filter moods based on period
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val moods = viewModel.getMoodsForDate(today)
        moodHistoryAdapter.submitList(moods)
    }
    
    private fun observeData() {
        viewModel.moods.observe(viewLifecycleOwner) { moods ->
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val todayMoods = moods.filter { it.date == today }
            moodHistoryAdapter.submitList(todayMoods.reversed())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
