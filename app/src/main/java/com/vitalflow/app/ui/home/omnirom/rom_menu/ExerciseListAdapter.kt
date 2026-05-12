package com.vitalflow.app.ui.home.omnirom.rom_menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.databinding.ItemExercisesBinding


class ExerciseListAdapter(private val callback: ItemClickListener) : ListAdapter<ProgramResponse.Exercise, ExerciseListAdapter.ViewHolder>(DIFF_CALLBACK) {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExercisesBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        getItem(position)?.let {
            holder.bind(it)
        }
    }


    interface ItemClickListener {
        fun onItemClicked(item: ProgramResponse.Exercise)
    }

    inner class ViewHolder(private val item: ItemExercisesBinding) : RecyclerView.ViewHolder(item.root) {
        fun bind(mData: ProgramResponse.Exercise) {
            item.title = mData.name ?: mData.description
            item.isSelectedExercise = mData.selectedExercise
            item.isCompletedExercise = mData.isExercisePerformed

            item.executePendingBindings()


            item.root.setOnClickListener {
                callback.onItemClicked(mData)
            }
        }

    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ProgramResponse.Exercise>() {
            override fun areItemsTheSame(oldItem: ProgramResponse.Exercise, newItem: ProgramResponse.Exercise): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: ProgramResponse.Exercise, newItem:ProgramResponse.Exercise): Boolean {
                return oldItem == newItem
            }

        }
    }


}
