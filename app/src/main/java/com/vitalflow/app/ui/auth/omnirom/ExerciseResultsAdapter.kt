package com.vitalflow.app.ui.auth.omnirom

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.ExerciseSum
import com.vitalflow.app.databinding.ItemExerciseResultBinding
import com.vitalflow.app.utils.extractRequiredFromJson

class ExerciseResultsAdapter : ListAdapter<ExerciseSum, ExerciseResultsAdapter.ViewHolder>(
    object : DiffUtil.ItemCallback<ExerciseSum>() {
        override fun areItemsTheSame(oldItem: ExerciseSum, newItem: ExerciseSum): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ExerciseSum, newItem: ExerciseSum): Boolean {
            return oldItem == newItem
        }
    }
) {
    private var daumSum: DaumSum? = null
    private val exerciseTitleMap = mutableMapOf<String, String>()
    private var pendingExerciseList: List<ExerciseSum>? = null

    fun setDaumSum(daumSum: DaumSum) {
        Log.d("ExerciseResultsAdapter", "setDaumSum called")
        this.daumSum = daumSum
        populateExerciseTitleMap(daumSum)

        // If there's a pending exercise list, process it now
        pendingExerciseList?.let { exercises ->
            Log.d("ExerciseResultsAdapter", "Processing pending exercise list with ${exercises.size} exercises")
            processAndSubmitList(exercises)
            pendingExerciseList = null
        }
    }

    private fun populateExerciseTitleMap(daumSum: DaumSum) {
        exerciseTitleMap.clear()

        // First populate with exercise names from rom program
        daumSum.romProgram?.exercises?.forEach { exercise ->
            val exerciseName = exercise.strapiOmniRomExercise?.name
            val exerciseId = exercise.id

            if (!exerciseName.isNullOrEmpty() && exerciseId != null) {
                exerciseTitleMap[exerciseId] = exerciseName
            }
        }

        // Then prioritize names from strapiOmniRomExercise2Sum in patient results
        daumSum.romPatientResults?.forEach { patientResult ->
            patientResult.results?.forEach { result ->
                val romProgramExerciseId = result.romProgramExerciseId
                val strapiName = result.romProgramExercise?.strapiOmniRomExercise?.name

                if (!strapiName.isNullOrEmpty() && romProgramExerciseId != null) {
                    // Always prioritize the name from strapiOmniRomExercise2Sum
                    exerciseTitleMap[romProgramExerciseId] = strapiName
                }
            }
        }

        Log.d("ExerciseResultsAdapter", "Exercise title map populated with ${exerciseTitleMap.size} entries: $exerciseTitleMap")
    }

    override fun submitList(list: List<ExerciseSum>?) {
        Log.d("ExerciseResultsAdapter", "submitList called with ${list?.size ?: 0} exercises")

        if (list == null) {
            super.submitList(null)
            return
        }

        // If we don't have DaumSum yet, store the list for later processing
        if (daumSum == null) {
            Log.d("ExerciseResultsAdapter", "DaumSum not set yet, storing exercise list for later processing")
            pendingExerciseList = list
            return
        }

        // If we have DaumSum but the title map is empty, repopulate it
        if (exerciseTitleMap.isEmpty()) {
            Log.d("ExerciseResultsAdapter", "Title map is empty, repopulating from existing DaumSum")
            daumSum?.let { populateExerciseTitleMap(it) }
        }

        processAndSubmitList(list)
    }

    private fun processAndSubmitList(list: List<ExerciseSum>) {
        Log.d("ExerciseResultsAdapter", "Processing exercise list with ${list.size} exercises")

        val processedList = list.map { exercise ->
            val exerciseId = exercise.id
            val mappedTitle = exerciseId?.let { exerciseTitleMap[it] }

            Log.d("ExerciseResultsAdapter", "Exercise ID: $exerciseId, Original name: ${exercise.strapiOmniRomExercise?.name}, Mapped name: $mappedTitle")

            if (!mappedTitle.isNullOrEmpty() && exercise.strapiOmniRomExercise != null) {
                exercise.copy(
                    strapiOmniRomExercise = exercise.strapiOmniRomExercise.copy(
                        name = mappedTitle
                    )
                )
            } else {
                exercise
            }
        }

        val reversedList = processedList.reversed()
        Log.d("ExerciseResultsAdapter", "Final processed list size: ${reversedList.size}")
        super.submitList(ArrayList(reversedList))
    }

    class ViewHolder(
        private val binding: ItemExerciseResultBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ExerciseSum) {
            binding.exercise = item
            binding.executePendingBindings()

            if (item.romResults?.isNotEmpty() == true) {
                val latestResult = item.romResults?.maxByOrNull {
                    it.createdAt?.toString() ?: ""
                }

                val normal = latestResult?.normal ?: 0
                val wfl = latestResult?.wfl ?: 0
                val value = extractRequiredFromJson(latestResult?.value, latestResult?.mobilityMapper)
                val score = extractRequiredFromJson(latestResult?.score, latestResult?.mobilityMapper)

                binding.normal.text = "${normal}°"
                binding.fwlvalue.text = "${wfl}°"

                binding.value.text = if (value != null) "${value}°" else "N/A°"

                // Get color based on score instead of range logic
                val textColor = when {
                    score == null -> Color.rgb(217, 54, 62)
                    score >= 75 -> Color.rgb(82, 196, 26)  // #52c41a - Green
                    score >= 40 -> Color.rgb(250, 173, 20) // #faad14 - Yellow/Orange
                    else -> Color.rgb(217, 54, 62)         // #d9363e - Re
                }

                binding.value.setTextColor(textColor)
            } else {
                binding.normal.text = "N/A°"
                binding.fwlvalue.text = "N/A°"
                binding.value.text = "N/A°"
                binding.value.setTextColor(Color.WHITE)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExerciseResultBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
