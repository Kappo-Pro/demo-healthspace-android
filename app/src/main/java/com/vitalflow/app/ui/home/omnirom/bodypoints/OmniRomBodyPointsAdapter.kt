package com.vitalflow.app.ui.home.omnirom.bodypoints

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.OmniROMProgramResponse
import com.vitalflow.app.databinding.ItemBodyInfoSelectionBinding


class OmniRomBodyPointsAdapter(private val callback: ItemClickListener): ListAdapter<OmniROMProgramResponse.ScanData, OmniRomBodyPointsAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBodyInfoSelectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    interface ItemClickListener {
        fun onItemClicked(item: OmniROMProgramResponse.ScanData)
    }

    inner class ViewHolder(private val item: ItemBodyInfoSelectionBinding): RecyclerView.ViewHolder(item.root) {
        fun bind(mData: OmniROMProgramResponse.ScanData) {
            item.data = mData
            item.executePendingBindings()

            item.root.setOnClickListener {
                callback.onItemClicked(mData)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object: DiffUtil.ItemCallback<OmniROMProgramResponse.ScanData>() {
            override fun areItemsTheSame(oldItem: OmniROMProgramResponse.ScanData, newItem: OmniROMProgramResponse.ScanData): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: OmniROMProgramResponse.ScanData, newItem: OmniROMProgramResponse.ScanData): Boolean {
                return oldItem.isSelected == newItem.isSelected // Only check isSelected for updates
            }
        }
    }
}

data class BodyPoint(
    var id: Int?,
    val title: String?,
    var isSelected: Boolean = false,
    val imageViews: MutableList<Int> = mutableListOf()
)
