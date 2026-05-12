package com.vitalflow.app.ui.home.omnirom.summary

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.databinding.ItemSummaryBinding

class SummaryAdapter(
    private var itemList: MutableList<OmniRomExerciseResponse.Daum> = mutableListOf(),
    private val onItemClick: (OmniRomExerciseResponse.Daum) -> Unit
) : RecyclerView.Adapter<SummaryAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemSummaryBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(itemList[position])
    }

    override fun getItemCount(): Int = itemList.size

    fun updateList(response: OmniRomExerciseResponse) {
        val oldSize = itemList.size
        itemList.addAll(response.data)
        notifyItemRangeInserted(oldSize, response.data.size)
    }

    fun clearList() {
        itemList.clear()
        notifyDataSetChanged()
    }

    inner class ViewHolder(
        private val binding: ItemSummaryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: OmniRomExerciseResponse.Daum) {
            binding.item = item
            binding.executePendingBindings()
            binding.root.setOnClickListener {
                onItemClick(item)
            }
            binding.button.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}

