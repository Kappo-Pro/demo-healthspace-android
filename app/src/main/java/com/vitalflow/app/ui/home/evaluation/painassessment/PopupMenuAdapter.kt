package com.vitalflow.app.ui.home.evaluation.painassessment
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.databinding.ItemPopupMenuBinding


class PopupMenuAdapter(
    private val items: List<MenuItem>,
    private val bodyPointId: Int?,
    private val onItemClick: (MenuItem, Int?) -> Unit
) : RecyclerView.Adapter<PopupMenuAdapter.MenuViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemPopupMenuBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class MenuViewHolder(
        private val binding: ItemPopupMenuBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MenuItem) {
            binding.apply {
                menuItem = item
                if (!item.isHeader) {
                    root.setOnClickListener { onItemClick(item, bodyPointId) }
                }
                executePendingBindings()
            }
        }
    }
}
