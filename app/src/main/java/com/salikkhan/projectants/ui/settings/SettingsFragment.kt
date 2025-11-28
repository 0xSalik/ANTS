package com.salikkhan.projectants.ui.settings

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import com.salikkhan.projectants.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadSettings()
        setupListeners()
    }

    private fun loadSettings() {
        val prefs = requireActivity().getSharedPreferences("AntsPrefs", Context.MODE_PRIVATE)
        val hopDistance = prefs.getInt("hopDistance", 4) // Default to 5 (index 4)
        val decayRate = prefs.getFloat("decayRate", 0.5f) // Default to 0.5
        val debugMode = prefs.getBoolean("debugMode", false)

        binding.hopDistanceSeekbar.progress = hopDistance
        binding.decayRateSeekbar.progress = ((decayRate - 0.1f) * 10).toInt()
        binding.debugModeSwitch.isChecked = debugMode

        // Set initial text
        binding.hopDistanceLabel.text = "Simulated Hop Distance (${hopDistance + 1})"
        binding.decayRateLabel.text = "Pheromone Decay Rate (${String.format("%.1f", decayRate)})"
    }

    private fun setupListeners() {
        val prefs = requireActivity().getSharedPreferences("AntsPrefs", Context.MODE_PRIVATE).edit()

        binding.hopDistanceSeekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = progress + 1
                binding.hopDistanceLabel.text = "Simulated Hop Distance ($value)"
                prefs.putInt("hopDistance", progress).apply()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.decayRateSeekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = 0.1f + (progress / 10.0f)
                binding.decayRateLabel.text = "Pheromone Decay Rate (${String.format("%.1f", value)})"
                prefs.putFloat("decayRate", value).apply()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.debugModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.putBoolean("debugMode", isChecked).apply()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
