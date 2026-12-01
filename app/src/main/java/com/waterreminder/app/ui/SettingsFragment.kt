package com.waterreminder.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.waterreminder.app.R
import com.waterreminder.app.data.PrefsManager
import com.waterreminder.app.databinding.FragmentSettingsBinding
import com.waterreminder.app.reminder.ReminderScheduler
import com.waterreminder.app.util.formatMinutes
import kotlin.math.roundToInt

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PrefsManager
    private var startMin = 0
    private var endMin = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        prefs = PrefsManager(requireContext())

        // Profil
        binding.etName.setText(prefs.name)
        if (prefs.weightKg > 0) binding.etWeight.setText(prefs.weightKg.toString())

        // Objectif
        binding.slider.addOnChangeListener { _, value, _ ->
            binding.tvGoalValue.text = getString(R.string.ml_format, value.toInt())
        }
        val goal = (prefs.dailyGoalMl.coerceIn(1000, 4000) / 100) * 100
        binding.slider.value = goal.toFloat()
        binding.tvGoalValue.text = getString(R.string.ml_format, goal)

        binding.btnSuggest.setOnClickListener {
            val weight = binding.etWeight.text.toString().toIntOrNull()
            if (weight == null || weight <= 0) {
                binding.tilWeight.error = getString(R.string.error_weight)
            } else {
                binding.tilWeight.error = null
                // Règle simple : environ 35 ml par kg
                val suggested = ((weight * 35 / 100.0).roundToInt() * 100).coerceIn(1000, 4000)
                binding.slider.value = suggested.toFloat()
            }
        }

        // Rappels
        binding.switchReminders.isChecked = prefs.remindersEnabled
        startMin = prefs.startMinutes
        endMin = prefs.endMinutes
        binding.btnStart.text = formatMinutes(startMin)
        binding.btnEnd.text = formatMinutes(endMin)
        binding.btnStart.setOnClickListener {
            pickTime(startMin) { startMin = it; binding.btnStart.text = formatMinutes(it) }
        }
        binding.btnEnd.setOnClickListener {
            pickTime(endMin) { endMin = it; binding.btnEnd.text = formatMinutes(it) }
        }
        binding.chipGroup.check(
            when (prefs.intervalMinutes) {
                30 -> R.id.chip30
                120 -> R.id.chip120
                else -> R.id.chip60
            }
        )

        binding.btnSave.setOnClickListener { save() }
    }

    private fun save() {
        if (endMin <= startMin) {
            Toast.makeText(requireContext(), R.string.error_time_range, Toast.LENGTH_SHORT).show()
            return
        }
        prefs.name = binding.etName.text.toString().trim()
        prefs.weightKg = binding.etWeight.text.toString().toIntOrNull() ?: 0
        prefs.dailyGoalMl = binding.slider.value.toInt()
        prefs.remindersEnabled = binding.switchReminders.isChecked
        prefs.startMinutes = startMin
        prefs.endMinutes = endMin
        prefs.intervalMinutes = when (binding.chipGroup.checkedChipId) {
            R.id.chip30 -> 30
            R.id.chip120 -> 120
            else -> 60
        }
        ReminderScheduler.apply(requireContext(), prefs)
        Toast.makeText(requireContext(), R.string.settings_saved, Toast.LENGTH_SHORT).show()
    }

    private fun pickTime(current: Int, onPicked: (Int) -> Unit) {
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(current / 60)
            .setMinute(current % 60)
            .build()
        picker.addOnPositiveButtonClickListener { onPicked(picker.hour * 60 + picker.minute) }
        picker.show(childFragmentManager, "time_picker")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
