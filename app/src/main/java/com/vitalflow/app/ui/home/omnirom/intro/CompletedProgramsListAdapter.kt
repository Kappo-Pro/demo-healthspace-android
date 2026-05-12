package com.vitalflow.app.ui.home.omnirom.intro

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.databinding.ItemCompletedProgramBinding


class CompletedProgramsListAdapter(private val callback: ItemClickListener) : ListAdapter<OmniRomExerciseResponse.Daum, CompletedProgramsListAdapter.ViewHolder>(DIFF_CALLBACK) {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val binding = ItemCompletedProgramBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        getItem(position)?.let {
            holder.bind(it)
        }
    }


    interface ItemClickListener {
        fun onItemClicked(item: OmniRomExerciseResponse.Daum)
    }

    inner class ViewHolder(private val item: ItemCompletedProgramBinding) : RecyclerView.ViewHolder(item.root) {
        fun bind(mData: OmniRomExerciseResponse.Daum) {
            item.title = mData.title
            item.exerciseCount = mData.exercises.size.toString() ?: "0"
            item.executePendingBindings()


            item.root.setOnClickListener {
                callback.onItemClicked(mData)
            }
        }

    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<OmniRomExerciseResponse.Daum>() {
            override fun areItemsTheSame(oldItem: OmniRomExerciseResponse.Daum, newItem: OmniRomExerciseResponse.Daum): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: OmniRomExerciseResponse.Daum, newItem:OmniRomExerciseResponse.Daum): Boolean {
                return oldItem == newItem
            }

        }
    }


}
