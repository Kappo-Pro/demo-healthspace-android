package com.vitalflow.app.ui.home.evaluation.painassessment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.HealthSignsResponse
import com.vitalflow.app.databinding.ItemSingleSelectionBinding

class PainAssesementItemSelectionAdapter (private val callback: ItemClickListener) : ListAdapter<HealthSignsResponse, PainAssesementItemSelectionAdapter.ViewHolder>(
    DIFF_CALLBACK
) {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSingleSelectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        getItem(position)?.let {
            holder.bind(it)
        }
    }


    interface ItemClickListener {
        fun onItemClicked(item: HealthSignsResponse)
    }

    inner class ViewHolder(private val item: ItemSingleSelectionBinding) : RecyclerView.ViewHolder(item.root) {
        fun bind(mData: HealthSignsResponse) {
            item.data = mData
            item.executePendingBindings()

        }

    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<HealthSignsResponse>() {
            override fun areItemsTheSame(oldItem: HealthSignsResponse, newItem: HealthSignsResponse): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: HealthSignsResponse, newItem: HealthSignsResponse): Boolean {
                return oldItem == newItem
            }

        }
    }


}
