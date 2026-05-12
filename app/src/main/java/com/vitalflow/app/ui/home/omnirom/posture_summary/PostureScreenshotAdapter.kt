package com.vitalflow.app.ui.home.omnirom.posture_summary

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.target.Target
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.ItemPostureScreenshotBinding
import com.vitalflow.app.utils.GlideApp
import java.util.Locale

class PostureScreenshotAdapter :
    ListAdapter<PostureSummaryResponse.PostureAnalytic, PostureScreenshotAdapter.ScreenshotViewHolder>(DIFF_CALLBACK) {

    private var onScreenshotClickListener: ((PostureSummaryResponse.PostureAnalytic) -> Unit)? = null

    fun setOnScreenshotClickListener(listener: (PostureSummaryResponse.PostureAnalytic) -> Unit) {
        onScreenshotClickListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScreenshotViewHolder {
        val binding = ItemPostureScreenshotBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ScreenshotViewHolder(binding, onScreenshotClickListener)
    }

    override fun onBindViewHolder(holder: ScreenshotViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ScreenshotViewHolder(
        private val binding: ItemPostureScreenshotBinding,
        private val onScreenshotClickListener: ((PostureSummaryResponse.PostureAnalytic) -> Unit)?
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PostureSummaryResponse.PostureAnalytic) {
            binding.analytic = item

           // binding.imageLoadingProgressBar.visibility = View.VISIBLE

            /*Glide.with(itemView.context)
                .load(item.screenshot)
                .into(binding.ScreenshotImage)

            binding.ScreenshotImage.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                if (binding.ScreenshotImage.drawable != null) {
                    binding.imageLoadingProgressBar.visibility = View.GONE
                }
            }*/

            GlideApp.with(itemView.context)
                .load(item.screenshot)
                .listener(object : com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {
                    override fun onLoadFailed(
                        e: com.bumptech.glide.load.engine.GlideException?,
                        model: Any?,
                        target: Target<Drawable>,
                        isFirstResource: Boolean
                    ): Boolean {
                        binding.imageLoadingProgressBar.visibility = View.GONE
                        Toast.makeText(binding.root.context, "Image loading failed", Toast.LENGTH_SHORT).show()
                        return false
                    }

                    override fun onResourceReady(
                        resource: Drawable,
                        model: Any,
                        target: Target<Drawable>?,
                        dataSource: DataSource,
                        isFirstResource: Boolean
                    ): Boolean {
                        binding.imageLoadingProgressBar.visibility = View.GONE
                        return false
                    }


                })
                .into(binding.ScreenshotImage)

            val viewTitle = when (item.view.lowercase(Locale.getDefault())) {
                "front" -> "Front"
                "back" -> "Back"
                "left" -> "Left"
                "right" -> "Right"
                else -> item.view.capitalize() + " View"
            }

            binding.exerciseNameText.text = viewTitle

            binding.root.setOnClickListener {
                onScreenshotClickListener?.invoke(item)
            }
            binding.executePendingBindings()
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<PostureSummaryResponse.PostureAnalytic>() {
            override fun areItemsTheSame(
                oldItem: PostureSummaryResponse.PostureAnalytic,
                newItem: PostureSummaryResponse.PostureAnalytic
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: PostureSummaryResponse.PostureAnalytic,
                newItem: PostureSummaryResponse.PostureAnalytic
            ): Boolean {
                return oldItem == newItem
            }
        }
    }
}
