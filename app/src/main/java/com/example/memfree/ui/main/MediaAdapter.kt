package com.example.memfree.ui.main

import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.memfree.R
import com.example.memfree.databinding.ItemMediaBinding
import com.example.memfree.domain.model.MediaItem

data class MediaRow(val item: MediaItem, val selected: Boolean)

class MediaAdapter(
    private val onToggle: (MediaItem) -> Unit,
) : ListAdapter<MediaRow, MediaAdapter.Holder>(Diff) {

    inner class Holder(private val binding: ItemMediaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(row: MediaRow) = with(binding.checkbox) {
            val size = Formatter.formatFileSize(context, row.item.sizeBytes)
            text = context.getString(R.string.media_item_label, size, row.item.name)
            setOnCheckedChangeListener(null) // avoid firing while rebinding
            isChecked = row.selected
            setOnCheckedChangeListener { _, _ -> onToggle(row.item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemMediaBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<MediaRow>() {
        override fun areItemsTheSame(a: MediaRow, b: MediaRow) = a.item.uri == b.item.uri
        override fun areContentsTheSame(a: MediaRow, b: MediaRow) = a == b
    }
}
