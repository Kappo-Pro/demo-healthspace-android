package com.vitalflow.app.ui.home.evaluation.evaluationsummary

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.databinding.ItemEvaluationDetailsBinding


class EvaluationDetailsAdapter(private val callback: ItemClickListener) : ListAdapter<EvaluationDetailsSummary, EvaluationDetailsAdapter.ViewHolder>(DIFF_CALLBACK) {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEvaluationDetailsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        getItem(position)?.let {
            holder.bind(it)
        }
    }


    interface ItemClickListener {
        fun onItemClicked(item: EvaluationDetailsSummary)
    }

    inner class ViewHolder(private val item: ItemEvaluationDetailsBinding) : RecyclerView.ViewHolder(item.root) {
        fun bind(mData: EvaluationDetailsSummary) {
            item.data = mData
            item.executePendingBindings()


            item.root.setOnClickListener {
                callback.onItemClicked(mData)
            }
        }

    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<EvaluationDetailsSummary>() {
            override fun areItemsTheSame(oldItem: EvaluationDetailsSummary, newItem: EvaluationDetailsSummary): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: EvaluationDetailsSummary, newItem:EvaluationDetailsSummary): Boolean {
                return oldItem == newItem
            }

        }
    }


}data class EvaluationDetailsSummary(
    var bodyPartName : String?=null,
    var painLevel : Int?=null,
    var aggravtingFactor:String?=null,
    var relievingFactor:String?=null,
    var cause:String?=null,
    var duration:String?=null,
    var frequency:String?=null,
    var status:String?=null
)
