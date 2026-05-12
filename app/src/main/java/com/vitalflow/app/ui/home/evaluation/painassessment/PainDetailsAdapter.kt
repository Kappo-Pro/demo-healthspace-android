package com.vitalflow.app.ui.home.evaluation.painassessment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.databinding.ItemPainDetailsBinding

class PainDetailsAdapter(
    private var items: MutableList<PainDetailsItem>,
    private val bodyPointId: Int?,
    private val onItemClick: (PainDetailsItem, Int?) -> Unit
) : RecyclerView.Adapter<PainDetailsAdapter.PainDetailsViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PainDetailsViewHolder {
        val binding = ItemPainDetailsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PainDetailsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PainDetailsViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    // Call this method to update an item’s selected values
    fun updateItem(title: String, selectedOptions: List<Pair<Int, String>>?) {
        val index = items.indexOfFirst { it.title.equals(title, ignoreCase = true) }
        if (index != -1) {
            items[index] = items[index].copy(selectedOptions = selectedOptions)
            notifyItemChanged(index)
        }
    }

    inner class PainDetailsViewHolder(
        private val binding: ItemPainDetailsBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PainDetailsItem) {
            binding.apply {
                painDetailsItem = item
                // Show the selected options joined by commas
              //  tvSelected.text = item.selectedOptions?.joinToString(", ") { it.second }
                optionsText = item.selectedOptions?.joinToString(", ") { "${it.second}" }
             //   tvSelected.text = item.selectedOptions?.joinToString(", ") { "${it.second}, " }
                root.setOnClickListener {
                    onItemClick(item, bodyPointId)
                }
                executePendingBindings()
            }
        }
    }
}

