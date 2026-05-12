package com.vitalflow.app.ui.home.omnirom.bodypoints
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.databinding.ItemTimerBinding

class TimerAdapter(
    private val items: List<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<TimerAdapter.TimerViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimerViewHolder {
        val binding = ItemTimerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TimerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TimerViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class TimerViewHolder(
        private val binding: ItemTimerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: String) {
            binding.apply {
                title = item

                root.setOnClickListener {
                    onItemClick(item)
                }

                tvBodyPart.setOnClickListener {
                    onItemClick(item)
                }

                executePendingBindings()
            }
        }
    }
}
interface OnTimerSelectedListener {
    fun onTimerSelected(selectedTimer: String, timerDuration: Long)
}

