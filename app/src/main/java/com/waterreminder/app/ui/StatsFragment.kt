package com.waterreminder.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.waterreminder.app.R
import com.waterreminder.app.data.AppDatabase
import com.waterreminder.app.data.DayTotal
import com.waterreminder.app.data.PrefsManager
import com.waterreminder.app.data.WaterEntry
import com.waterreminder.app.databinding.FragmentStatsBinding
import com.waterreminder.app.util.todayString
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

class StatsFragment : Fragment() {

    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PrefsManager

    private var totals: List<DayTotal> = emptyList()
    private var todayEntries: List<WaterEntry> = emptyList()
    private var weekMode = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        prefs = PrefsManager(requireContext())
        val dao = AppDatabase.get(requireContext()).waterDao()
        setupChart()

        binding.toggle.addOnButtonCheckedListener { _, id, checked ->
            if (checked) {
                weekMode = id == R.id.btnWeek
                render()
            }
        }
        binding.toggle.check(R.id.btnWeek)

        val from = LocalDate.now().minusDays(59).toString()
        val today = todayString()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { dao.totalsSince(from).collect { totals = it; render() } }
                launch { dao.entriesForDay(today).collect { todayEntries = it; render() } }
            }
        }
    }

    private fun setupChart() = with(binding.chart) {
        val secondary = ContextCompat.getColor(requireContext(), R.color.text_secondary)
        description.isEnabled = false
        legend.isEnabled = false
        axisRight.isEnabled = false
        setScaleEnabled(false)
        setTouchEnabled(false)
        setFitBars(true)
        axisLeft.apply {
            axisMinimum = 0f
            textColor = secondary
            gridColor = ContextCompat.getColor(requireContext(), R.color.primary_light)
            setDrawAxisLine(false)
        }
        xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            setDrawGridLines(false)
            granularity = 1f
            textColor = secondary
        }
        setNoDataText("")
    }

    private fun render() {
        val b = _binding ?: return
        val goal = prefs.dailyGoalMl
        if (weekMode) renderWeek(goal) else renderDay()
        b.chart.invalidate()
        renderSummary(goal)
    }

    private fun renderWeek(goal: Int) {
        val primary = ContextCompat.getColor(requireContext(), R.color.primary)
        val success = ContextCompat.getColor(requireContext(), R.color.success)
        val map = totals.associate { it.date to it.total }
        val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }

        val entries = days.mapIndexed { i, d -> BarEntry(i.toFloat(), (map[d.toString()] ?: 0).toFloat()) }
        val set = BarDataSet(entries, "").apply {
            setColors(entries.map { if (it.y >= goal) success else primary })
            setDrawValues(false)
        }
        val chart = binding.chart
        chart.data = BarData(set).apply { barWidth = 0.6f }
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(
            days.map { it.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
        )
        chart.xAxis.labelCount = 7

        chart.axisLeft.removeAllLimitLines()
        chart.axisLeft.addLimitLine(LimitLine(goal.toFloat(), getString(R.string.goal_line)).apply {
            lineColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
            textColor = lineColor
            lineWidth = 1.5f
            textSize = 10f
            enableDashedLine(12f, 8f, 0f)
            labelPosition = LimitLine.LimitLabelPosition.RIGHT_TOP
        })
        chart.axisLeft.axisMaximum = maxOf(goal * 1.25f, (entries.maxOf { it.y }) * 1.1f)
    }

    private fun renderDay() {
        val primary = ContextCompat.getColor(requireContext(), R.color.primary)
        val hourly = FloatArray(24)
        todayEntries.forEach {
            val hour = Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).hour
            hourly[hour] += it.amountMl.toFloat()
        }
        val entries = hourly.mapIndexed { h, v -> BarEntry(h.toFloat(), v) }
        val set = BarDataSet(entries, "").apply {
            color = primary
            setDrawValues(false)
        }
        val chart = binding.chart
        chart.data = BarData(set).apply { barWidth = 0.7f }
        chart.xAxis.valueFormatter = IndexAxisValueFormatter((0..23).map { "${it}h" })
        chart.xAxis.labelCount = 6
        chart.axisLeft.removeAllLimitLines()
        chart.axisLeft.axisMaximum = maxOf(500f, hourly.max() * 1.2f)
    }

    private fun renderSummary(goal: Int) {
        val map = totals.associate { it.date to it.total }
        val avg = (0..6).sumOf { map[LocalDate.now().minusDays(it.toLong()).toString()] ?: 0 } / 7
        val best = totals.maxOfOrNull { it.total } ?: 0

        // Série : jours consécutifs où l'objectif est atteint (aujourd'hui compte s'il est atteint)
        var day = LocalDate.now()
        if ((map[day.toString()] ?: 0) < goal) day = day.minusDays(1)
        var streak = 0
        while ((map[day.toString()] ?: 0) >= goal) {
            streak++
            day = day.minusDays(1)
        }

        binding.tvAvg.text = String.format(Locale.getDefault(), "%,d", avg)
        binding.tvBest.text = String.format(Locale.getDefault(), "%,d", best)
        binding.tvStreak.text = streak.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
