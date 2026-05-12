package com.vitalflow.app.ui.home.omnirom.results

import android.graphics.Color
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.ICommonRepository
import com.vitalflow.app.data.model.response.*
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.asLRValueOrNull
import com.vitalflow.app.utils.extractValueForExercise
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

@HiltViewModel
class ScoreDetailViewModel @Inject constructor(
    private val commonRepository: ICommonRepository
) : BaseViewModel() {

    private val _bodyPartTitle = MutableLiveData<String>()
    val bodyPartTitle: LiveData<String> = _bodyPartTitle

    private val _averageScore = MutableLiveData<String>()
    val averageScore: LiveData<String> = _averageScore

    private val _exerciseDetails = MutableLiveData<List<ExerciseDetailItem>>()
    val exerciseDetails: LiveData<List<ExerciseDetailItem>> = _exerciseDetails

    private val _functionalMobilityTitleResId = MutableLiveData<Int>()
    val functionalMobilityTitleResId: LiveData<Int> = _functionalMobilityTitleResId

    private val _functionalMobilityDescriptionResId = MutableLiveData<Int>()
    val functionalMobilityDescriptionResId: LiveData<Int> = _functionalMobilityDescriptionResId

    private val _functionalMobilityColor = MutableLiveData<Int>()
    val functionalMobilityColor: LiveData<Int> = _functionalMobilityColor

    private val _functionalMobilityDrawable = MutableLiveData<Int>()
    val functionalMobilityDrawable: LiveData<Int> = _functionalMobilityDrawable

    private val _averageScoreDrawable = MutableLiveData<Int>()
    val averageScoreDrawable: LiveData<Int> = _averageScoreDrawable

    private val _showProgress = MutableLiveData<Boolean>()
    val showProgress: LiveData<Boolean> = _showProgress

    fun fetchRomSessionData(bodyPart: String, romSessionId: String) {
        _showProgress.postValue(true)
        viewModelScope.launch(Dispatchers.IO) {
            val response = makeApiCall {
                commonRepository.getOmniRomSelectedSession(romSessionId)
            }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        _showProgress.postValue(false)
                        response.data?.let { setBodyPartData(bodyPart, it) }
                            ?: hideProgressAndShowMsg("No data found")
                    }
                    is ApiResponse.Error -> hideProgressAndShowMsg(response.message)
                }
            }
        }
    }

    /* ========================= Core Logic ========================= */

    private fun setBodyPartData(bodyPart: String, daumSum: DaumSum) {
        _bodyPartTitle.value = getBodyPartDisplayName(bodyPart)

        val items = mutableListOf<ExerciseDetailItem>()

        daumSum.romPatientResults?.forEach { patientResult ->
            patientResult.results?.forEach { result ->

                val exerciseName =
                    result.romProgramExercise?.strapiOmniRomExercise?.name ?: return@forEach

                if (mapExerciseNameToBodyPart(exerciseName) != bodyPart) return@forEach

                val lrFromPt = patientResult.validatedValuePt?.asLRValueOrNull()
                val lrFromVal = patientResult.validatedValue?.asLRValueOrNull()
                val hasLeft = lrFromPt?.left != null || lrFromVal?.left != null
                val hasRight = lrFromPt?.right != null || lrFromVal?.right != null
                val nameHasSide = isSideSpecifiedInName(exerciseName)

                if ((hasLeft || hasRight) && !nameHasSide) {

                    if (hasRight) {
                        items.add(
                            buildItem("Right $exerciseName", result, patientResult)
                        )
                    }

                    if (hasLeft) {
                        items.add(
                            buildItem("Left $exerciseName", result, patientResult)
                        )
                    }

                } else {
                    items.add(
                        buildItem(exerciseName, result, patientResult)
                    )
                }
            }
        }

        val avg = items.mapNotNull { it.score.toDoubleOrNull() }
            .average()
            .takeIf { !it.isNaN() } ?: 0.0

        _averageScore.value = avg.roundToInt().toString()
        _exerciseDetails.value = items

        applyFunctionalMobility(avg)
    }

    /* ========================= Item Builder ========================= */

    private fun buildItem(
        displayName: String,
        result: ResultSum,
        parent: RomPatientResultSum
    ): ExerciseDetailItem {

        val raw = extractValueForExercise(parent, displayName, result.value)

        val actual = raw
            ?.takeIf { it.isFinite() }
            ?.roundToInt()
            ?: 0

        val score = calculateScore(result, raw)

        return ExerciseDetailItem(
            exerciseName = displayName,
            normalValue = result.normal?.toString() ?: "0",
            wflValue = result.wfl?.toString() ?: "0",
            actualValue = actual.toString(),
            score = score.toString()
        )
    }

    /* ========================= Shared Logic (MATCHES ADAPTER) ========================= */

    private fun calculateScore(
        result: ResultSum?,
        rawValue: Double?
    ): Int {
        if (result == null) return 0

        val value = rawValue?.toFloat() ?: 0f
        val normal = result.normal?.toFloat() ?: 0f

        val percentage = if (normal == 0f) {
            max(100f - value, 0f)
        } else {
            (value / normal) * 100f
        }

        return percentage.coerceIn(0f, 100f).toInt()
    }

    /* ========================= Helpers ========================= */

    private fun isSideSpecifiedInName(name: String?): Boolean {
        return name?.contains("left", true) == true || name?.contains("right", true) == true
    }

    private fun mapExerciseNameToBodyPart(name: String): String? {
        val n = name.lowercase()
        return when {
            n.contains("neck") -> "neck"
            n.contains("spine") || n.contains("lumbar") -> "spine"

            n.contains("left shoulder") -> "leftShoulder"
            n.contains("right shoulder") -> "rightShoulder"

            n.contains("left elbow") -> "leftElbow"
            n.contains("right elbow") -> "rightElbow"

            n.contains("left wrist") -> "leftWrist"
            n.contains("right wrist") -> "rightWrist"

            n.contains("left hip") -> "leftHip"
            n.contains("right hip") -> "rightHip"

            n.contains("left knee") -> "leftKnee"
            n.contains("right knee") -> "rightKnee"

            else -> null
        }
    }

    private fun getBodyPartDisplayName(bodyPart: String): String {
        return when (bodyPart) {
            "leftShoulder" -> "Left Shoulder"
            "rightShoulder" -> "Right Shoulder"
            "leftElbow" -> "Left Elbow"
            "rightElbow" -> "Right Elbow"
            "leftHip" -> "Left Hip"
            "rightHip" -> "Right Hip"
            "leftKnee" -> "Left Knee"
            "rightKnee" -> "Right Knee"
            "leftWrist" -> "Left Wrist"
            "rightWrist" -> "Right Wrist"
            "neck" -> "Neck"
            "spine" -> "Spine"
            else -> bodyPart
        }
    }

    private fun applyFunctionalMobility(score: Double) {
        val (title, desc, color, bg, scoreBg) = when {
            score >= 90 -> Quintuple(
                R.string.optimal_mobility,
                R.string.optimal_mobility_description,
                Color.parseColor("#2DF728"),
                R.drawable.green_section_background,
                R.drawable.green_score_background
            )
            score >= 75 -> Quintuple(
                R.string.functional_mobility,
                R.string.functional_mobility_description,
                Color.parseColor("#2DF728"),
                R.drawable.green_section_background,
                R.drawable.green_score_background
            )
            score >= 60 -> Quintuple(
                R.string.moderate_restriction,
                R.string.moderate_restriction_description,
                Color.parseColor("#FAAD14"),
                R.drawable.orange_section_background,
                R.drawable.orange_score_background
            )
            score >= 40 -> Quintuple(
                R.string.restricted_mobility,
                R.string.restricted_mobility_description,
                Color.parseColor("#FAAD14"),
                R.drawable.orange_section_background,
                R.drawable.orange_score_background
            )
            score >= 20 -> Quintuple(
                R.string.severely_restricted,
                R.string.severely_restricted_description,
                Color.parseColor("#A42525"),
                R.drawable.red_section_background,
                R.drawable.red_score_background
            )
            else -> Quintuple(
                R.string.critically_impaired,
                R.string.critically_impaired_description,
                Color.parseColor("#A42525"),
                R.drawable.red_section_background,
                R.drawable.red_score_background
            )
        }

        _functionalMobilityTitleResId.value = title
        _functionalMobilityDescriptionResId.value = desc
        _functionalMobilityColor.value = color
        _functionalMobilityDrawable.value = bg
        _averageScoreDrawable.value = scoreBg
    }
}

/* ========================= Models ========================= */

data class ExerciseDetailItem(
    val exerciseName: String,
    val normalValue: String,
    val wflValue: String,
    val actualValue: String,
    val score: String
)

data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

