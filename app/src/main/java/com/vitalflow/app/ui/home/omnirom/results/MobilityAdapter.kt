package com.vitalflow.app.ui.home.omnirom.results

import android.content.Context
import android.graphics.PorterDuff
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.ExerciseSum
import com.vitalflow.app.data.model.response.ResultSum
import com.vitalflow.app.data.model.response.RomPatientResultSum
import com.vitalflow.app.databinding.ItemMobilityResultBinding
import com.vitalflow.app.databinding.ItemExerciseMeasurementBinding
import com.vitalflow.app.utils.getThemedColor
import kotlin.math.max
import kotlin.math.roundToInt
import com.vitalflow.app.utils.asLRValueOrNull
import com.vitalflow.app.utils.extractValueForExercise

class MobilityAdapter(private val photoClickListener: OnPhotoClickListener) :
    RecyclerView.Adapter<MobilityAdapter.MobilityViewHolder>() {

    private val mobilityCategories = listOf(
        MobilityCategory(
            "Optimal Mobility", 90, 100,
            "Exceptional mobility and flexibility, moving effortlessly with full range. Ideal for Peak Performance.",
            R.color.color_2DF728, "90 - 100"
        ),
        MobilityCategory(
            "Functional Mobility", 75, 89,
            "Strong and agile, with minimal mobility restrictions that do not impact daily activities. Well balanced movement patterns.",
            R.color.color_2DF728, "75 - 89"
        ),
        MobilityCategory(
            "Moderate Restriction", 60, 74,
            "May affect certain activities due to moderate mobility loss with some stiffness or limitations. Needs targeted mobility work.",
            R.color.color_FAAD14, "60 - 74"
        ),
        MobilityCategory(
            "Restricted Mobility", 40, 59,
            "Noticeable loss of mobility, occasional discomfort and movement inefficiencies. Requires corrective exercises.",
            R.color.color_FAAD14, "40 - 59"
        ),
        MobilityCategory(
            "Severely Restricted", 20, 39,
            "Significant movement restrictions impacting daily activities. Higher risk of stiffness, pain or injury that needs Rehabilitation.",
            R.color.color_A42525, "20 - 39"
        ),
        MobilityCategory(
            "Critically Impaired", 0, 19,
            "Severe mobility limitations, possibly affecting independence. Urgent intervention required.",
            R.color.color_A42525, "Below 20"
        )
    )

    private val expandedPositions = mutableSetOf<Int>()
    private var daumSum: DaumSum? = null
    private var exercisesByCategory = mutableMapOf<Int, List<ExerciseSum>>()
    private val exerciseTitleMap = mutableMapOf<String, String>()

    interface OnPhotoClickListener {
        fun onPhotoClick(
            screenshotUrl: String?,
            romResultId: String?,
            patientResult: RomPatientResultSum?,
            exerciseName: String?,
            actualValue: String?
        )
    }

    fun setDaumSum(daumSum: DaumSum) {
        this.daumSum = daumSum
        populateExerciseTitleMap(daumSum)
        categorizeExercises()
        notifyDataSetChanged()
    }

    private fun populateExerciseTitleMap(daumSum: DaumSum) {
        exerciseTitleMap.clear()

        daumSum.romProgram?.exercises?.forEach { exercise ->
            val exerciseName = exercise.strapiOmniRomExercise?.name
            val exerciseId = exercise.id

            if (!exerciseName.isNullOrEmpty() && exerciseId != null) {
                exerciseTitleMap[exerciseId] = exerciseName
            }
        }

        daumSum.romPatientResults?.forEach { patientResult ->
            patientResult.results?.forEach { result ->
                val romProgramExerciseId = result.romProgramExerciseId
                val strapiName = result.romProgramExercise?.strapiOmniRomExercise?.name

                if (!strapiName.isNullOrEmpty() && romProgramExerciseId != null) {
                    exerciseTitleMap[romProgramExerciseId] = strapiName
                }
            }
        }
    }

    private fun parseCreatedAtToEpochMillis(createdAt: String?): Long {
        if (createdAt.isNullOrEmpty()) return 0L
        return try {
            java.time.Instant.parse(createdAt).toEpochMilli()
        } catch (e: Exception) {
            // fallback: try common formats or just hashcode
            try {
                java.time.OffsetDateTime.parse(createdAt).toInstant().toEpochMilli()
            } catch (e2: Exception) {
                createdAt.hashCode().toLong()
            }
        }
    }

    private fun categorizeExercises() {
        exercisesByCategory.clear()
        expandedPositions.clear()

        val ds = daumSum ?: return

        // Build list of pairs (result, parent)
        val allResultPairs: List<Pair<ResultSum, RomPatientResultSum>> = ds.romPatientResults
            ?.flatMap { parent ->
                (parent.results ?: emptyList<ResultSum>()).map { result -> Pair(result, parent) }
            } ?: emptyList()

        // Build latest pair per exerciseId for O(1) lookup later
        val latestPairByExercise: Map<String, Pair<ResultSum, RomPatientResultSum>> =
            allResultPairs
                .groupBy { it.first.romProgramExerciseId } // key: exerciseId
                .mapNotNull { entry ->
                    val exerciseId = entry.key
                    if (exerciseId == null) return@mapNotNull null
                    val latestPair = entry.value.maxByOrNull { pair ->
                        parseCreatedAtToEpochMillis(pair.first.createdAt?.toString())
                    }
                    latestPair?.let { exerciseId to it }
                }
                .toMap()

        mobilityCategories.forEachIndexed { index, category ->
            val exercisesInCategory = ds.romProgram?.exercises?.filter { exercise ->
                val exerciseId = exercise.id ?: return@filter false
                val exerciseName = exercise.strapiOmniRomExercise?.name

                val latestPair = latestPairByExercise[exerciseId]
                if (latestPair != null) {
                    val (latestResult, parentPatientResult) = latestPair

                    // Prefer validatedValuePt -> validatedValue from parent; else fallback to result.value
                    val calculatedScore: Int =
                        calculateScore(latestResult, parentPatientResult, exerciseName)

                    calculatedScore >= category.minScore && calculatedScore <= category.maxScore
                } else {
                    false
                }
            } ?: emptyList()

            exercisesByCategory[index] = exercisesInCategory

            if (exercisesInCategory.isNotEmpty()) {
                expandedPositions.add(index)
            }
        }

        Log.d(
            "MobilityAdapter",
            "Categorized exercises: ${exercisesByCategory.size} categories with exercises"
        )
    }

    /**
     * Pick a numeric value for the exercise using:
     * 1) parent.validatedValuePt (left/right or single)
     * 2) parent.validatedValue (left/right or single)
     * 3) fallback to resultValue
     *
     * If exerciseName contains "left" or "right", prefer that side.
     *
     * If validatedAnomaly == false -> return resultValue (ignore validated)
     */

    /**
     * Calculate score using chosen value (left/right/single/fallback) based on exerciseName.
     */
    private fun calculateScore(
        result: ResultSum?,
        romPatientResultSum: RomPatientResultSum,
        exerciseName: String? = null
    ): Int {
        if (result == null) return 0

        val rawValue: Double? = extractValueForExercise(romPatientResultSum, exerciseName, result.value)
        val value: Float = rawValue?.toFloat() ?: 0f

        val normal = result.normal?.toFloat() ?: 0f

        val percentage = if (normal == 0f) {
            // When normal is 0, use the alternative formula: max(100 - value, 0)
            max(100f - value, 0f)
        } else {
            // Standard formula: (value / normal) * 100
            (value / normal) * 100f
        }

        // Clamp percentage to reasonable range (0-100)
        val clampedPercentage = percentage.coerceIn(0f, 100f)

        Log.d("MobilityAdapter", "Calculated percentage: $percentage, Clamped: $clampedPercentage")

        return clampedPercentage.toInt()
    }

    private fun getScreenshotUrlForExercise(exerciseId: String): String? {
        val daumSum = this.daumSum ?: return null
        daumSum.romPatientResults?.forEach { patientResult ->
            patientResult.results?.forEach { result ->
                if (result.romProgramExerciseId == exerciseId) {
                    // Get the screenshot URL from the patient result (not screenshotUrl)
                    val screenshotUrl = patientResult.screenshot
                    Log.d(
                        "MobilityAdapter",
                        "Found screenshot URL for exercise $exerciseId: $screenshotUrl"
                    )
                    return screenshotUrl
                }
            }
        }

        Log.d("MobilityAdapter", "No screenshot URL found for exercise $exerciseId")
        return null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MobilityViewHolder {
        val binding = DataBindingUtil.inflate<ItemMobilityResultBinding>(
            LayoutInflater.from(parent.context),
            R.layout.item_mobility_result,
            parent,
            false
        )
        return MobilityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MobilityViewHolder, position: Int) {
        val category = mobilityCategories[position]
        val exercises = exercisesByCategory[position] ?: emptyList()
        val isExpanded = expandedPositions.contains(position)
        val hasExercises = exercises.isNotEmpty()

        holder.bind(category, exercises, isExpanded, hasExercises)
    }

    override fun getItemCount(): Int = mobilityCategories.size

    inner class MobilityViewHolder(
        private val binding: ItemMobilityResultBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            category: MobilityCategory,
            exercises: List<ExerciseSum>,
            isExpanded: Boolean,
            hasExercises: Boolean
        ) {
            binding.category = category
            binding.isExpanded = isExpanded
            binding.hasExercises = hasExercises
            binding.executePendingBindings()

            val headerColor = ContextCompat.getColor(itemView.context, category.colorRes)
            val headerDrawable = GradientDrawable().apply {
                setColor(headerColor)
                if (isExpanded) {
                    cornerRadii = floatArrayOf(
                        12.dpToPx(itemView.context).toFloat(),
                        12.dpToPx(itemView.context).toFloat(), // top-left
                        12.dpToPx(itemView.context).toFloat(),
                        12.dpToPx(itemView.context).toFloat(), // top-right
                        0f,
                        0f,
                        0f,
                        0f
                    )
                } else {
                    cornerRadius = 12.dpToPx(itemView.context).toFloat()
                }
            }
            binding.headerContainer.background = headerDrawable
            if (isExpanded) {
                val contentDrawable = GradientDrawable().apply {
                    setColor(itemView.context.getThemedColor(R.attr.scoreDetailBg)) // Your content background color
                    cornerRadii = floatArrayOf(
                        0f,
                        0f, // top-left
                        0f,
                        0f, // top-right
                        12.dpToPx(itemView.context).toFloat(),
                        12.dpToPx(itemView.context).toFloat(), // bottom-right
                        12.dpToPx(itemView.context).toFloat(),
                        12.dpToPx(itemView.context).toFloat()  // bottom-left
                    )
                }
                binding.expandedContent.background = contentDrawable
            }
            binding.headerContainer.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    if (expandedPositions.contains(position)) {
                        expandedPositions.remove(position)
                    } else {
                        // Optional: Collapse others when a new one is expanded
                        val previousExpandedPosition = expandedPositions.firstOrNull()
                        expandedPositions.clear()
                        if (previousExpandedPosition != null && previousExpandedPosition != position) {
                            notifyItemChanged(previousExpandedPosition)
                        }
                        expandedPositions.add(position)
                    }
                    notifyItemChanged(position)
                }
            }

            if (isExpanded) {
                if (hasExercises) {
                    populateExerciseData(exercises)
                } else {
                    showNoDataFound()
                }
            }
        }

        private fun populateExerciseData(exercises: List<ExerciseSum>) {

            binding.measurementSection.removeAllViews()

            exercises.forEach { exercise ->
                // We'll create bindings dynamically for each displayed row (single or split left/right)
                val exerciseId = exercise.id ?: return@forEach
                val originalExerciseName = exerciseTitleMap[exerciseId] ?: "Unknown Exercise"

                val latestPair = getLatestResultPairForExercise(exerciseId)
                if (latestPair == null) {
                    return@forEach
                }
                val (latestResult, parentPatientResult) = latestPair

                // Determine availability of left/right values
                val lrFromPt = parentPatientResult.validatedValuePt?.asLRValueOrNull()
                val lrFromVal = parentPatientResult.validatedValue?.asLRValueOrNull()
                val hasLeft = (lrFromPt?.left != null) || (lrFromVal?.left != null)
                val hasRight = (lrFromPt?.right != null) || (lrFromVal?.right != null)
                val nameHasSide = isSideSpecifiedInName(originalExerciseName)

                if ((hasLeft || hasRight) && !nameHasSide) {
                    // Show Right first if available
                    if (hasRight) {
                        val rightName = "Right $originalExerciseName"
                        val rightRaw = extractValueForExercise(parentPatientResult, "right", latestResult.value)
                        val rightActual = rightRaw
                            ?.takeIf { it.isFinite() }
                            ?.roundToInt()
                            ?: 0
                        val rightScore = calculateScore(latestResult, parentPatientResult, "right")

                        val rightBinding = DataBindingUtil.inflate<ItemExerciseMeasurementBinding>(
                            LayoutInflater.from(itemView.context),
                            R.layout.item_exercise_measurement,
                            binding.measurementSection,
                            false
                        )
                        val rightData = ExerciseDisplayData(
                            exerciseName = rightName,
                            normalValue = latestResult.normal ?: 0,
                            wflValue = latestResult.wfl ?: 0,
                            actualValue = rightActual,
                            score = rightScore.toDouble(),
                            screenshotUrl = parentPatientResult.screenshot,
                            patientResult = parentPatientResult,
                            romResultId = parentPatientResult.id,
                            photoClickListener = this@MobilityAdapter.photoClickListener
                        )
                        rightBinding.exerciseData = rightData
                        rightBinding.executePendingBindings()
                        styleExerciseBinding(rightBinding, rightScore)
                        binding.measurementSection.addView(rightBinding.root)
                    }

                    // Show Left second if available
                    if (hasLeft) {
                        val leftName = "Left $originalExerciseName"
                        val leftRaw = extractValueForExercise(parentPatientResult, "left", latestResult.value)
                        val leftActual = leftRaw
                            ?.takeIf { it.isFinite() }
                            ?.roundToInt()
                            ?: 0
                        val leftScore = calculateScore(latestResult, parentPatientResult, "left")

                        val leftBinding = DataBindingUtil.inflate<ItemExerciseMeasurementBinding>(
                            LayoutInflater.from(itemView.context),
                            R.layout.item_exercise_measurement,
                            binding.measurementSection,
                            false
                        )
                        val leftData = ExerciseDisplayData(
                            exerciseName = leftName,
                            normalValue = latestResult.normal ?: 0,
                            wflValue = latestResult.wfl ?: 0,
                            actualValue = leftActual,
                            score = leftScore.toDouble(),
                            screenshotUrl = parentPatientResult.screenshot,
                            patientResult = parentPatientResult,
                            romResultId = parentPatientResult.id,
                            photoClickListener = this@MobilityAdapter.photoClickListener
                        )
                        leftBinding.exerciseData = leftData
                        leftBinding.executePendingBindings()
                        styleExerciseBinding(leftBinding, leftScore)
                        binding.measurementSection.addView(leftBinding.root)
                    }
                } else {
                    val calculatedScore = calculateScore(latestResult, parentPatientResult, originalExerciseName)
                    val actualValueRaw = extractValueForExercise(parentPatientResult, originalExerciseName, latestResult.value)
                    val actualValue = actualValueRaw
                        ?.takeIf { it.isFinite() }
                        ?.roundToInt()
                        ?: 0


                    val exerciseBinding = DataBindingUtil.inflate<ItemExerciseMeasurementBinding>(
                        LayoutInflater.from(itemView.context),
                        R.layout.item_exercise_measurement,
                        binding.measurementSection,
                        false
                    )

                    val exerciseData = ExerciseDisplayData(
                        exerciseName = originalExerciseName,
                        normalValue = latestResult.normal ?: 0,
                        wflValue = latestResult.wfl ?: 0,
                        actualValue = actualValue,
                        score = calculatedScore.toDouble(),
                        screenshotUrl = parentPatientResult.screenshot,
                        patientResult = parentPatientResult,
                        romResultId = parentPatientResult.id,
                        photoClickListener = this@MobilityAdapter.photoClickListener,
                    )

                    exerciseBinding.exerciseData = exerciseData
                    exerciseBinding.executePendingBindings()

                    styleExerciseBinding(exerciseBinding, calculatedScore)
                    binding.measurementSection.addView(exerciseBinding.root)
                }
            }
        }

        private fun showNoDataFound() {
            binding.measurementSection.removeAllViews()

            val noDataLayout = LinearLayout(itemView.context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                setPadding(32, 32, 32, 32)
            }

            val logoImageView = android.widget.ImageView(itemView.context).apply {
                setImageResource(R.drawable.inbox_icon)

                setColorFilter(
                    ContextCompat.getColor(context, R.color.white),
                    PorterDuff.Mode.SRC_IN
                )

                layoutParams = LinearLayout.LayoutParams(
                    48.dpToPx(context),
                    48.dpToPx(context)
                ).apply {
                    setMargins(0, 0, 0, 16.dpToPx(context))
                }
            }


            val noDataTextView = android.widget.TextView(itemView.context).apply {
                text = "No data found"
                textSize = 16f
                setTextColor(ContextCompat.getColor(itemView.context, R.color.white))
                gravity = android.view.Gravity.CENTER
            }

            noDataLayout.addView(logoImageView)
            noDataLayout.addView(noDataTextView)

            binding.measurementSection.addView(noDataLayout)
        }

        private fun getLatestResultForExercise(exerciseId: String): RomPatientResultSum? {
            val daumSum = this@MobilityAdapter.daumSum ?: return null

            val matchingPatientResults = daumSum.romPatientResults?.filter { patientResult ->
                patientResult.results?.any { result -> result.romProgramExerciseId == exerciseId } == true
            }

            return matchingPatientResults?.maxByOrNull { it.createdAt.toString() }
        }

        /**
         * Returns Pair<ResultSum, RomPatientResultSum> for latest result for the given exerciseId,
         * or null if none exists.
         */
        private fun getLatestResultPairForExercise(exerciseId: String): Pair<ResultSum, RomPatientResultSum>? {
            val ds = this@MobilityAdapter.daumSum ?: return null

            // Build pairs (result, parent) and filter for this exerciseId
            val pairs = ds.romPatientResults
                ?.flatMap { parent ->
                    (parent.results ?: emptyList<ResultSum>()).map { result -> Pair(result, parent) }
                }
                ?.filter { (result, _) -> result.romProgramExerciseId == exerciseId }
                ?: emptyList()

            return pairs.maxByOrNull { pair -> parseCreatedAtToEpochMillis(pair.first.createdAt?.toString()) }
        }

        private fun Int.dpToPx(context: android.content.Context): Int {
            return (this * context.resources.displayMetrics.density).toInt()
        }

        /** Returns true if the exercise name already contains left/right (case-insensitive) */
        private fun isSideSpecifiedInName(name: String?): Boolean {
            if (name.isNullOrBlank()) return false
            return name.contains("left", ignoreCase = true) || name.contains("right", ignoreCase = true)
        }

        /** Apply color/style to an ItemExerciseMeasurementBinding based on calculated score */
        private fun styleExerciseBinding(binding: ItemExerciseMeasurementBinding, calculatedScore: Int) {
            val textColor: Int
            val backgroundRes: Int

            when {
                calculatedScore >= 75 -> {
                    textColor = ContextCompat.getColor(itemView.context, R.color.color_2DF728)
                    backgroundRes = R.drawable.green_score_background
                }
                calculatedScore >= 40 -> {
                    textColor = ContextCompat.getColor(itemView.context, R.color.color_FAAD14)
                    backgroundRes = R.drawable.orange_score_background
                }
                else -> {
                    textColor = ContextCompat.getColor(itemView.context, R.color.color_A42525)
                    backgroundRes = R.drawable.red_score_background
                }
            }

            binding.actualValue.setTextColor(textColor)
            binding.scoreValue.setBackgroundResource(backgroundRes)
        }
    }

    data class MobilityCategory(
        val title: String,
        val minScore: Int,
        val maxScore: Int,
        val description: String,
        val colorRes: Int,
        val displayRange: String
    )

    data class ExerciseDisplayData(
        val exerciseName: String,
        val normalValue: Int,
        val wflValue: Int,
        val actualValue: Int?,
        val score: Double?,
        val screenshotUrl: String?,
        val romResultId: String?,
        val patientResult: RomPatientResultSum?,
        private val photoClickListener: OnPhotoClickListener?
    ) {
        fun onPhotoClick() {
            screenshotUrl?.let { url ->
                photoClickListener?.onPhotoClick(url, romResultId, patientResult,exerciseName,actualValue.toString())
            }
        }

        val isPhotoClickable: Boolean
            get() = !screenshotUrl.isNullOrEmpty()
    }
}

