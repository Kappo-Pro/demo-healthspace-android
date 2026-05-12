package com.vitalflow.app.ui.home.omnirom.results

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.databinding.ItemEditSessionBinding


class OmniRomExerciseEditListAdapter(private val callback: ItemClickListener) : ListAdapter<ProgramResponse.Exercise, OmniRomExerciseEditListAdapter.ViewHolder>(DIFF_CALLBACK) {

    fun updateItems(newItems: List<ProgramResponse.Exercise>) {
        submitList(newItems.toList())
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEditSessionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        getItem(position)?.let {
            holder.bind(it)
        }
    }


   fun interface ItemClickListener {
        fun onItemClicked(item: ProgramResponse.Exercise)
    }

    inner class ViewHolder(private val item: ItemEditSessionBinding) : RecyclerView.ViewHolder(item.root) {
        fun bind(mData: ProgramResponse.Exercise) {
            item.title = mData.name ?: mData.description
            item.data = mData
          /*  if (mData.reference?.value == null){
                mData.selectedExercise = true
            }*/
           // item.score ="180"
        //    item.isSelectedExercise = mData.selectedExercise
            item.executePendingBindings()


            item.root.setOnClickListener {
                mData.selectedExercise = !mData.selectedExercise
                notifyItemChanged(position)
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
