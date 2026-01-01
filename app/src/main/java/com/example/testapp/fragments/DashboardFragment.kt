package com.example.testapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.testapp.R
import com.example.testapp.adapters.RecentMoodsAdapter
import com.example.testapp.databinding.FragmentDashboardBinding
import com.example.testapp.viewmodel.WellnessViewModel

class DashboardFragment : Fragment() {
    
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: WellnessViewModel
    private lateinit var recentMoodsAdapter: RecentMoodsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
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
        recentMoodsAdapter = RecentMoodsAdapter()
        binding.recentMoodsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recentMoodsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.btnAddWater.setOnClickListener {
            // Add water intake - could open a dialog or increment counter
            Toast.makeText(context, "Water added! 💧", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnLogMood.setOnClickListener {
            // Navigate to mood fragment
            try {
                findNavController().navigate(R.id.moodFragment)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error opening mood journal", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.btnCompleteHabit.setOnClickListener {
            // Navigate to habits fragment
            try {
                findNavController().navigate(R.id.habitsFragment)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error opening habits", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun observeData() {
        viewModel.todayCompletionPercentage.observe(viewLifecycleOwner) { percentage ->
            binding.progressBar.progress = percentage.toInt()
            binding.progressText.text = "${percentage.toInt()}% Complete"
        }
        
        viewModel.dailySteps.observe(viewLifecycleOwner) { steps ->
            binding.stepsText.text = "$steps steps"
        }
        
        viewModel.moods.observe(viewLifecycleOwner) { moods ->
            // Show recent moods (last 5)
            val recentMoods = moods.takeLast(5).reversed()
            recentMoodsAdapter.submitList(recentMoods)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
