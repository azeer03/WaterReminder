package com.waterreminder.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.waterreminder.app.R
import com.waterreminder.app.data.AppDatabase
import com.waterreminder.app.data.PrefsManager
import com.waterreminder.app.data.WaterDao
import com.waterreminder.app.databinding.FragmentHomeBinding
import com.waterreminder.app.util.todayString
import kotlinx.coroutines.launch
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var dao: WaterDao
    private lateinit var prefs: PrefsManager

    private val adapter = EntryAdapter { entry ->
        viewLifecycleOwner.lifecycleScope.launch { dao.delete(entry) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        prefs = PrefsManager(requireContext())
        dao = AppDatabase.get(requireContext()).waterDao()

        val name = prefs.name
        binding.tvGreeting.text =
            if (name.isBlank()) getString(R.string.greeting_anonymous) else getString(R.string.greeting, name)
        binding.tvGoalSubtitle.text = getString(R.string.goal_today, prefs.dailyGoalMl)

        binding.entriesList.layoutManager = LinearLayoutManager(requireContext())
        binding.entriesList.adapter = adapter
        binding.btnAdd.setOnClickListener {
            AddWaterBottomSheet().show(parentFragmentManager, "add_water")
        }

        val today = todayString()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { dao.totalForDay(today).collect { updateProgress(it) } }
                launch {
                    dao.entriesForDay(today).collect { list ->
                        adapter.submitList(list)
                        binding.tvEmpty.isVisible = list.isEmpty()
                    }
                }
            }
        }
    }

    private fun updateProgress(total: Int) {
        val goal = prefs.dailyGoalMl
        val percent = (total * 100 / goal).coerceAtMost(100)
        binding.progress.setProgressCompat(percent, true)
        binding.tvTotal.text = String.format(Locale.getDefault(), "%,d", total)
        binding.tvGoalOf.text = getString(R.string.of_goal, goal)
        binding.tvPercent.text = getString(R.string.percent_format, percent)
        binding.tvMessage.text =
            if (total >= goal) getString(R.string.goal_reached)
            else getString(R.string.remaining, goal - total)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
