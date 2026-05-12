package com.vitalflow.app.ui.home.intake

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.core.text.HtmlCompat
import androidx.core.view.setPadding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.request.target.Target
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.FunctionalGoalsResponse


import com.vitalflow.app.databinding.ItemBodyInfoSelectionBinding
import com.vitalflow.app.databinding.ItemFunctionalGoalsBinding
import com.vitalflow.app.databinding.ItemSlideBinding
import com.vitalflow.app.utils.GlideApp

class GoalsAdapter(private val callback: ItemClickListener): ListAdapter<FunctionalGoalsResponse, GoalsAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemFunctionalGoalsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    interface ItemClickListener {
        fun onItemClicked(item: FunctionalGoalsResponse)
    }

    inner class ViewHolder(private val item: ItemFunctionalGoalsBinding): RecyclerView.ViewHolder(item.root) {
        fun bind(mData: FunctionalGoalsResponse) {
            item.data = mData
            item.executePendingBindings()

            item.tvDesc.text = HtmlCompat.fromHtml(
                mData.description ?: "",
                HtmlCompat.FROM_HTML_MODE_LEGACY
            )



                val image = when (mData.title) {
                    "Managing Discomfort" -> R.drawable.ic_managing_human
                    "Functional Independence & Daily Living" -> R.drawable.ic_functional_human
                    "Performance Enhancement" -> R.drawable.ic_performance_human
                    "Injury Prevention" -> R.drawable.ic_injury_human
                    "Holistic Well-being & Quality of Life\n" -> R.drawable.ic_holistic_human
                    else -> R.drawable.human_walking // optional fallback
                }

                Glide.with(item.root.context)
                    //.load(mData.thumbnail)
                    .load(image)
                  //  .placeholder(image)
                    // .error(R.drawable.error_image) // optional
                    .into(item.ivThumbnail)

            item.root.setOnClickListener {
                callback.onItemClicked(mData)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object: DiffUtil.ItemCallback<FunctionalGoalsResponse>() {
            override fun areItemsTheSame(oldItem: FunctionalGoalsResponse, newItem: FunctionalGoalsResponse): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: FunctionalGoalsResponse, newItem: FunctionalGoalsResponse): Boolean {
                return oldItem.id == newItem.id
            }
        }
    }
}
