package com.vitalflow.app.ui.home.omnirom.results

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.R
import com.vitalflow.app.databinding.ItemScoreDetailBinding

class ScoreDetailAdapter :
    ListAdapter<ExerciseDetailItem, ScoreDetailAdapter.ScoreDetailViewHolder>(
        ScoreDetailDiffCallback()
    ) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreDetailViewHolder {
        val binding: ItemScoreDetailBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.item_score_detail,
            parent,
            false
        )
        return ScoreDetailViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScoreDetailViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ScoreDetailViewHolder(private val binding: ItemScoreDetailBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ExerciseDetailItem) {
            binding.exerciseNameText.text = cleanExerciseName(item.exerciseName)
            binding.normalValue.text = item.normalValue
            binding.wflValue.text = item.wflValue
            binding.actualValue.text = item.actualValue
            binding.scoreValue.text = item.score

            // Get score value for color/background determination
            val score = item.score.toDoubleOrNull() ?: 0.0

            // Determine color and background based on score ranges (same as functional mobility logic)
            val (textColor, backgroundResource) = when {
                score >= 90 -> Pair(
                    Color.parseColor("#2DF728"), // Green
                    R.drawable.green_score_background
                )

                score >= 75 -> Pair(
                    Color.parseColor("#2DF728"),
                    R.drawable.green_score_background
                )

                score >= 60 -> Pair(
                    Color.parseColor("#FAAD14"),
                    R.drawable.orange_score_background
                )

                score >= 40 -> Pair(
                    Color.parseColor("#FAAD14"),
                    R.drawable.orange_score_background
                )

                score >= 20 -> Pair(
                    Color.parseColor("#A42525"), // Red
                    R.drawable.red_score_background
                )

                else -> Pair(
                    Color.parseColor("#A42525"), // Red
                    R.drawable.red_score_background
                )
            }

            // Apply color to actualValue text
            binding.actualValue.setTextColor(textColor)

            // Apply background to scoreValue
            binding.scoreValue.setBackgroundResource(backgroundResource)

            binding.executePendingBindings()
        }

        private fun cleanExerciseName(exerciseName: String): String {
            val bodyParts = listOf(
                "neck", "spine", "lumbar",
                "left shoulder", "right shoulder",
                "left elbow", "right elbow",
                "left hip", "right hip",
                "left knee", "right knee",
                "left wrist", "right wrist",
                "shoulder", "elbow", "hip", "knee", "wrist" // Generic body parts
            )

            val lowerCaseName = exerciseName.lowercase().trim()

            for (bodyPart in bodyParts) {
                if (lowerCaseName.startsWith(bodyPart)) {
                    val cleanedName = exerciseName.substring(bodyPart.length).trim()
                    return if (cleanedName.isNotEmpty()) {
                        cleanedName.replaceFirstChar { it.uppercase() }
                    } else {
                        exerciseName
                    }
                }
            }

            return exerciseName
        }
    }

    private class ScoreDetailDiffCallback : DiffUtil.ItemCallback<ExerciseDetailItem>() {
        override fun areItemsTheSame(
            oldItem: ExerciseDetailItem,
            newItem: ExerciseDetailItem
        ): Boolean {
            return oldItem.exerciseName == newItem.exerciseName
        }

        override fun areContentsTheSame(
            oldItem: ExerciseDetailItem,
            newItem: ExerciseDetailItem
        ): Boolean {
            return oldItem == newItem
        }
    }
}
