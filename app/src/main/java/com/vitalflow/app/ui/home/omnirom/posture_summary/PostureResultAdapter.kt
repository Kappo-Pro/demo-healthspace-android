package com.vitalflow.app.ui.home.omnirom.posture_summary;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView;
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PostureSummaryResponse;
import com.vitalflow.app.databinding.ItemPostureResultBinding;
import android.widget.TextView

class PostureResultAdapter : RecyclerView.Adapter<PostureResultAdapter.ViewHolder>() {

    private val bodyParts = listOf("Head", "Ear", "Shoulder", "Elbow", "Hip", "Knee", "Ankle")
    private var postureAnalytics: List<PostureSummaryResponse.PostureAnalytic> = emptyList()

    fun submitPostureData(postureDaum: PostureSummaryResponse.PostureDaum) {
        this.postureAnalytics = postureDaum.postureAnalytics
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPostureResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(bodyParts[position])
    }

    override fun getItemCount(): Int = bodyParts.size

    inner class ViewHolder(private val binding: ItemPostureResultBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(bodyPart: String) {
            binding.exerciseName.text = bodyPart
            val propertyName = bodyPart.lowercase()

            val frontAnalytic = postureAnalytics.firstOrNull { it.view.equals("front", true) }
            val rightAnalytic = postureAnalytics.firstOrNull { it.view.equals("right", true) }
            val leftAnalytic = postureAnalytics.firstOrNull { it.view.equals("left", true) }
            val backAnalytic = postureAnalytics.firstOrNull { it.view.equals("back", true) }

            fun formatValueWithBackground(textView: TextView, value: Long?) {
                when {
                    value == null -> {
                        textView.text = "-"
                        textView.background = null // No background if value is null
                    }
                    value == 0L -> {
                        textView.text = "0"
                        textView.background = ContextCompat.getDrawable(textView.context, R.drawable.pill_background_green)
                    }
                    else -> {
                        // Display the value with sign
                        textView.text = value.toString()
                        textView.background = ContextCompat.getDrawable(textView.context, R.drawable.pill_background_red)
                    }
                }
            }

            when (propertyName) {
                "head" -> {
                    formatValueWithBackground(binding.frontValue, frontAnalytic?.head)
                    formatValueWithBackground(binding.rightValue, rightAnalytic?.head)
                    formatValueWithBackground(binding.leftValue, leftAnalytic?.head)
                    formatValueWithBackground(binding.backValue, backAnalytic?.head)
                }
                "ear" -> {
                    formatValueWithBackground(binding.frontValue, frontAnalytic?.ear)
                    formatValueWithBackground(binding.rightValue, rightAnalytic?.ear)
                    formatValueWithBackground(binding.leftValue, leftAnalytic?.ear)
                    formatValueWithBackground(binding.backValue, backAnalytic?.ear)
                }
                "shoulder" -> {
                    formatValueWithBackground(binding.frontValue, frontAnalytic?.shoulder)
                    formatValueWithBackground(binding.rightValue, rightAnalytic?.shoulder)
                    formatValueWithBackground(binding.leftValue, leftAnalytic?.shoulder)
                    formatValueWithBackground(binding.backValue, backAnalytic?.shoulder)
                }
                "elbow" -> {
                    formatValueWithBackground(binding.frontValue, frontAnalytic?.elbow)
                    formatValueWithBackground(binding.rightValue, rightAnalytic?.elbow)
                    formatValueWithBackground(binding.leftValue, leftAnalytic?.elbow)
                    formatValueWithBackground(binding.backValue, backAnalytic?.elbow)
                }
                "hip" -> {
                    formatValueWithBackground(binding.frontValue, frontAnalytic?.hip)
                    formatValueWithBackground(binding.rightValue, rightAnalytic?.hip)
                    formatValueWithBackground(binding.leftValue, leftAnalytic?.hip)
                    formatValueWithBackground(binding.backValue, backAnalytic?.hip)
                }
                "knee" -> {
                    formatValueWithBackground(binding.frontValue, frontAnalytic?.knee)
                    formatValueWithBackground(binding.rightValue, rightAnalytic?.knee)
                    formatValueWithBackground(binding.leftValue, leftAnalytic?.knee)
                    formatValueWithBackground(binding.backValue, backAnalytic?.knee)
                }
                "ankle" -> {
                    formatValueWithBackground(binding.frontValue, frontAnalytic?.ankle)
                    formatValueWithBackground(binding.rightValue, rightAnalytic?.ankle)
                    formatValueWithBackground(binding.leftValue, leftAnalytic?.ankle)
                    formatValueWithBackground(binding.backValue, backAnalytic?.ankle)
                }
            }
        }
    }
}
