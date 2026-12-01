package com.waterreminder.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.waterreminder.app.R
import com.waterreminder.app.data.AppDatabase
import com.waterreminder.app.data.WaterEntry
import com.waterreminder.app.databinding.BottomSheetAddWaterBinding
import com.waterreminder.app.util.todayString
import kotlinx.coroutines.launch

class AddWaterBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAddWaterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = BottomSheetAddWaterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val amounts = mapOf(R.id.chip150 to 150, R.id.chip250 to 250, R.id.chip500 to 500)

        binding.etAmount.setText("250")
        binding.chipGroup.setOnCheckedStateChangeListener { _, ids ->
            ids.firstOrNull()?.let { id -> amounts[id]?.let { binding.etAmount.setText(it.toString()) } }
        }

        binding.btnConfirm.setOnClickListener {
            val amount = binding.etAmount.text.toString().toIntOrNull()
            if (amount == null || amount <= 0 || amount > 3000) {
                binding.tilAmount.error = getString(R.string.error_amount)
                return@setOnClickListener
            }
            val dao = AppDatabase.get(requireContext()).waterDao()
            viewLifecycleOwner.lifecycleScope.launch {
                dao.insert(WaterEntry(amountMl = amount, timestamp = System.currentTimeMillis(), date = todayString()))
                dismiss()
            }
        }
        binding.btnCancel.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
