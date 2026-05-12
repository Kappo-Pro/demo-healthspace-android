package com.vitalflow.app.ui.home.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.databinding.ItemMenuChildBinding
import com.vitalflow.app.databinding.ItemMenuHeaderBinding

class MenuAdapter(
private val items: List<MenuItem>,
private val onChildClick: (String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_CHILD = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is MenuItem.Header -> VIEW_TYPE_HEADER
            is MenuItem.Child -> VIEW_TYPE_CHILD
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val binding = ItemMenuHeaderBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                HeaderViewHolder(binding)
            }
            VIEW_TYPE_CHILD -> {
                val binding = ItemMenuChildBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                ChildViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is MenuItem.Header -> (holder as HeaderViewHolder).bind(item)
            is MenuItem.Child -> (holder as ChildViewHolder).bind(item, onChildClick)
        }
    }

    override fun getItemCount(): Int = items.size

    inner class HeaderViewHolder(private val item: ItemMenuHeaderBinding) :
        RecyclerView.ViewHolder(item.root) {
        fun bind(mData: MenuItem.Header) {
            item.data = mData
            item.executePendingBindings()
        }
    }

    inner class ChildViewHolder(private val item: ItemMenuChildBinding) :
        RecyclerView.ViewHolder(item.root) {
        fun bind(mData: MenuItem.Child, onClick: (String) -> Unit) {
            item.data = mData
            item.root.setOnClickListener { onClick((item.data as MenuItem.Child).name) }

        }
    }
}

