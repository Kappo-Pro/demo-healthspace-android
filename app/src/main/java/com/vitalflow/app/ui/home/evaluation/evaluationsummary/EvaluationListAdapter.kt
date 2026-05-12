package com.vitalflow.app.ui.home.evaluation.evaluationsummary

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.databinding.ItemEvaluationBinding


class EvaluationListAdapter(private val callback: ItemClickListener) : ListAdapter<EvaluationSession, EvaluationListAdapter.ViewHolder>(DIFF_CALLBACK) {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEvaluationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        getItem(position)?.let {
            holder.bind(it)
        }
    }


    interface ItemClickListener {
        fun onItemClicked(item: EvaluationSession)
    }

    inner class ViewHolder(private val item: ItemEvaluationBinding) : RecyclerView.ViewHolder(item.root) {
        fun bind(mData: EvaluationSession) {
            item.data = mData
            item.executePendingBindings()


            item.root.setOnClickListener {
                callback.onItemClicked(mData)
            }
        }

    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<EvaluationSession>() {
            override fun areItemsTheSame(oldItem: EvaluationSession, newItem: EvaluationSession): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: EvaluationSession, newItem:EvaluationSession): Boolean {
                return oldItem == newItem
            }

        }
    }


}
