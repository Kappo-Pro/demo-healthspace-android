package com.vitalflow.app.ui.home.omnirom.posture_summary

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.ItemPostureDateBinding

class PostureSummaryAdapter(
    private var postureItems: List<PostureSummaryResponse.PostureDaum> = emptyList(),
    private val onItemClick: (PostureSummaryResponse.PostureDaum) -> Unit
) : RecyclerView.Adapter<PostureSummaryAdapter.PostureViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostureViewHolder {
        val binding = ItemPostureDateBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PostureViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostureViewHolder, position: Int) {
        holder.bind(postureItems[position])
    }

    override fun getItemCount(): Int = postureItems.size

    fun updateList(newList: List<PostureSummaryResponse.PostureDaum>) {
        val oldSize = postureItems.size
        val newSize = newList.size
        postureItems = newList

        if (oldSize == 0) {
            notifyDataSetChanged()
        } else if (newSize > oldSize) {
            notifyItemRangeInserted(oldSize, newSize - oldSize)
        } else {
            notifyDataSetChanged()
        }
    }

    inner class PostureViewHolder(private val binding: ItemPostureDateBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(postureItems[position])
                }
            }
        }

        fun bind(item: PostureSummaryResponse.PostureDaum) {
            binding.postureitem = item
            binding.dateTextView.text = item.createdAt
            binding.executePendingBindings()
        }
    }
}
