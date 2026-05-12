package com.vitalflow.app.ui.home.evaluation.healthsigns

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.PainOptionsResponse
import com.vitalflow.app.databinding.ItemHealthsignsMedicalBinding


class HealthMedicalAdapter(private val callback: ItemClickListener,private val isCheckDisplay: Boolean = true) : ListAdapter<PainOptionsResponse.PainFactor, HealthMedicalAdapter.ViewHolder>(DIFF_CALLBACK) {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHealthsignsMedicalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        getItem(position)?.let {
            holder.bind(it)
        }
    }


    interface ItemClickListener {
        fun onItemClicked(item: PainOptionsResponse.PainFactor)
    }

    inner class ViewHolder(private val item: ItemHealthsignsMedicalBinding) : RecyclerView.ViewHolder(item.root) {
        fun bind(mData: PainOptionsResponse.PainFactor) {
            item.data = mData
            item.isCheckDisplay = isCheckDisplay
            item.executePendingBindings()

            item.root.setOnClickListener {
                mData.selected = !mData.selected
                notifyItemChanged(position)
                callback.onItemClicked(mData)

            }
        }

    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<PainOptionsResponse.PainFactor>() {
            override fun areItemsTheSame(oldItem: PainOptionsResponse.PainFactor, newItem: PainOptionsResponse.PainFactor): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: PainOptionsResponse.PainFactor, newItem:PainOptionsResponse.PainFactor): Boolean {
                return oldItem == newItem
            }

        }
    }


}
