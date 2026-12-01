package com.waterreminder.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.waterreminder.app.R
import com.waterreminder.app.data.PrefsManager
import com.waterreminder.app.databinding.ActivityOnboardingBinding
import com.waterreminder.app.databinding.ItemOnboardingBinding

data class Slide(@StringRes val title: Int, @StringRes val desc: Int, @DrawableRes val icon: Int)

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private val slides = listOf(
        Slide(R.string.ob1_title, R.string.ob1_desc, R.drawable.ic_drop),
        Slide(R.string.ob2_title, R.string.ob2_desc, R.drawable.ic_bell),
        Slide(R.string.ob3_title, R.string.ob3_desc, R.drawable.ic_stats)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.pager.adapter = OnboardingAdapter(slides)
        updateUi(0)
        binding.pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = updateUi(position)
        })

        binding.btnNext.setOnClickListener {
            val page = binding.pager.currentItem
            if (page < slides.lastIndex) binding.pager.currentItem = page + 1 else finishOnboarding()
        }
        binding.btnSkip.setOnClickListener { finishOnboarding() }
    }

    private fun updateUi(position: Int) {
        val last = position == slides.lastIndex
        binding.btnNext.setText(if (last) R.string.start else R.string.next)
        binding.btnSkip.visibility = if (last) View.INVISIBLE else View.VISIBLE

        binding.dots.removeAllViews()
        slides.indices.forEach { i ->
            val active = i == position
            val dot = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(if (active) 24 else 8), dp(8)).apply {
                    marginEnd = dp(8)
                }
                setBackgroundResource(if (active) R.drawable.dot_active else R.drawable.dot_inactive)
            }
            binding.dots.addView(dot)
        }
    }

    private fun finishOnboarding() {
        PrefsManager(this).onboardingDone = true
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

class OnboardingAdapter(private val slides: List<Slide>) :
    RecyclerView.Adapter<OnboardingAdapter.VH>() {

    class VH(val b: ItemOnboardingBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemOnboardingBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = slides.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = slides[position]
        holder.b.ivIcon.setImageResource(s.icon)
        holder.b.tvTitle.setText(s.title)
        holder.b.tvDesc.setText(s.desc)
    }
}
