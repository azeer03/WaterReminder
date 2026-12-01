package com.waterreminder.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.waterreminder.app.R
import com.waterreminder.app.data.WaterEntry
import com.waterreminder.app.databinding.ItemEntryBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class EntryAdapter(private val onDelete: (WaterEntry) -> Unit) :
    ListAdapter<WaterEntry, EntryAdapter.VH>(Diff) {

    class VH(val b: ItemEntryBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = getItem(position)
        holder.b.tvAmount.text = holder.itemView.context.getString(R.string.ml_format, e.amountMl)
        holder.b.tvTime.text = Instant.ofEpochMilli(e.timestamp)
            .atZone(ZoneId.systemDefault()).toLocalTime()
            .format(DateTimeFormatter.ofPattern("HH:mm"))
        holder.b.btnDelete.setOnClickListener { onDelete(e) }
    }

    private object Diff : DiffUtil.ItemCallback<WaterEntry>() {
        override fun areItemsTheSame(a: WaterEntry, b: WaterEntry) = a.id == b.id
        override fun areContentsTheSame(a: WaterEntry, b: WaterEntry) = a == b
    }
}
