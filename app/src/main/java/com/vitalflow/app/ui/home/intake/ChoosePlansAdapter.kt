package com.vitalflow.app.ui.home.intake

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.OmniROMProgramResponse
import com.vitalflow.app.data.model.response.PlanResponse
import com.vitalflow.app.databinding.ItemBodyInfoSelectionBinding
import com.vitalflow.app.databinding.ItemSlideBinding

class ChoosePlansAdapter(private val callback: ItemClickListener): ListAdapter<PlanResponse, ChoosePlansAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemSlideBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    interface ItemClickListener {
        fun onItemClicked(item: PlanResponse)
    }

    inner class ViewHolder(private val item: ItemSlideBinding): RecyclerView.ViewHolder(item.root) {
        fun bind(mData: PlanResponse) {
            item.data = mData
            item.executePendingBindings()

            item.tvDesc.text = HtmlCompat.fromHtml(
                mData.description ?: "",
                HtmlCompat.FROM_HTML_MODE_LEGACY
            )
            val image = when (mData.planType) {
                "screening" -> R.drawable.ic_screening
                "earlyIntervention" -> R.drawable.ic_prevention
                "virtualPt" -> R.drawable.ic_virtualpt
                else -> R.drawable.placeholder_image // optional fallback
            }

            Glide.with(item.root.context)
                .load(mData.thumbnail)
                .placeholder(image)
               // .error(R.drawable.error_image) // optional
                .into(item.ivSlider)

            item.clMain.setBackgroundResource(
                when (mData.planType) {
                    "screening" -> R.drawable.bg_linear_gradient_screening
                    "earlyIntervention" -> R.drawable.bg_linear_gradient_prevention
                    else -> R.drawable.bg_linear_gradient_virtualpt
                }
            )
            listOf(
                item.root,
                item.ivSlider,
                item.clMain,
               // item.bgOverlay
            ).forEach { view ->
                view.setOnClickListener { callback.onItemClicked(mData) }
            }



        }
    }

    companion object {
        private val DIFF_CALLBACK = object: DiffUtil.ItemCallback<PlanResponse>() {
            override fun areItemsTheSame(oldItem: PlanResponse, newItem: PlanResponse): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: PlanResponse, newItem: PlanResponse): Boolean {
                return oldItem.id == newItem.id
            }
        }
    }
}
