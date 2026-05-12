package com.vitalflow.app.ui.home.omnirom.posture_summary.result

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PostureSummaryResponse

class PostureSummaryResultAdapter(private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var postureAnalytics: List<PostureSummaryResponse.PostureAnalytic> = emptyList()

    fun submitPostureData(
        postureDaum: PostureSummaryResponse.PostureDaum
    ) {
        this.postureAnalytics = postureDaum.postureAnalytics
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int) = position

    override fun getItemCount() = postureAnalytics.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(context)
        val view = when (viewType) {
            0 -> inflater.inflate(R.layout.item_posture_front, parent, false)
            1 -> inflater.inflate(R.layout.item_posture_left, parent, false)
            2 -> inflater.inflate(R.layout.item_posture_right, parent, false)
            else -> inflater.inflate(R.layout.item_posture_back, parent, false)
        }
        return GenericViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val postureData = when (position) {
            0 -> postureAnalytics.find { it.view == "front" }
            1 -> postureAnalytics.find { it.view == "left" }
            2 -> postureAnalytics.find { it.view == "right" }
            3 -> postureAnalytics.find { it.view == "back" }
            else -> postureAnalytics.find { it.view == "front" }
        }

        postureAnalytics[position]
        val itemView = holder.itemView as ConstraintLayout

        val allPoints = mapOf(
            "Head" to postureData?.head,
            "LeftEar" to postureData?.ear,
            "LeftHip" to postureData?.hip,
            "LeftKnee" to postureData?.knee,
            "LeftAnkle" to postureData?.ankle,
            "LeftElbow" to postureData?.elbow,
            "LeftShoulder" to postureData?.shoulder,
            "RightEar" to postureData?.ear,
            "RightHip" to postureData?.hip,
            "RightKnee" to postureData?.knee,
            "RightAnkle" to postureData?.ankle,
            "RightElbow" to postureData?.elbow,
            "RightShoulder" to postureData?.shoulder
        )

        val screenshotBtn = itemView.findViewById<TextView>(R.id.screenshotPop)

        screenshotBtn.setOnClickListener {
            postureData?.screenshot?.let { url ->
                showImagePopup(itemView.context, url)
            }
        }

        val filteredPoints = when (postureData?.view?.lowercase()) {
            "left" -> allPoints.filterKeys { it.startsWith("Left") }
            "right" -> allPoints.filterKeys { it.startsWith("Right") }
            "back" -> allPoints.filterKeys { it.startsWith("Right") || it.startsWith("Left") }
            "front" -> allPoints
            else -> allPoints
        }

        for ((key, value) in filteredPoints) {
            val imageViewId =
                itemView.resources.getIdentifier("iv$key", "id", itemView.context.packageName)
            val imageView = itemView.findViewById<ImageView>(imageViewId)

            imageView?.setBackgroundResource(getScoreBackground(value))
        }
    }

    private fun showImagePopup(context: Context, imageUrl: String) {
        // 1. Context Safety Check
        if (context is Activity && (context.isFinishing || context.isDestroyed)) return

        val dialog = Dialog(context)
        dialog.setContentView(R.layout.item_image_preview)

        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
            setDimAmount(0.5f)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }

        val imageView = dialog.findViewById<ImageView>(R.id.ivImagePreview)
        val progressBar = dialog.findViewById<ProgressBar>(R.id.progressBar)
        val btnClose = dialog.findViewById<View>(R.id.btnClose)

        btnClose.setOnClickListener { dialog.dismiss() }

        progressBar.visibility = View.VISIBLE
        imageView.visibility = View.INVISIBLE

        Glide.with(context)
            .load(imageUrl)
            .placeholder(R.drawable.posture_front)
            .error(R.drawable.posture_front)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>,
                    isFirstResource: Boolean
                ): Boolean {
                    progressBar.visibility = View.GONE
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable>,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    progressBar.visibility = View.GONE
                    imageView.visibility = View.VISIBLE
                    return false
                }
            })
            .into(imageView)

        dialog.show()
    }

    private fun getScoreBackground(score: Long?): Int {
        if (score == null) return R.drawable.posture_dot_background_48ff64
        return when {
            score <= 0 -> R.drawable.posture_dot_background_48ff64
            score in 1..5 -> R.drawable.posture_dot_background_ffd448
            else -> R.drawable.posture_dot_background_ff4848
        }
    }

    inner class GenericViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
}
