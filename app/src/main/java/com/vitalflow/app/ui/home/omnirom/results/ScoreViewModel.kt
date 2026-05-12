package com.vitalflow.app.ui.home.omnirom.results

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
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
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class ScoreViewModel @Inject constructor(
    private val commonRepository: ICommonRepository
) : BaseViewModel() {



    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: LiveData<String> = _selectedDate

    private val _resultsTitle = MutableLiveData("Results")
    val resultsTitle: LiveData<String> = _resultsTitle

    private val _overallScore = MutableLiveData("0")
    val overallScore: LiveData<String> = _overallScore

    private val _daumSum = MutableLiveData<DaumSum?>()
    val daumSum: LiveData<DaumSum?> = _daumSum

    private val _highlightedBodyParts = MutableLiveData<Set<String>>(emptySet())
    val highlightedBodyParts: LiveData<Set<String>> = _highlightedBodyParts

    private val _bodyPartScores = MutableLiveData<Map<String, Double>>(emptyMap())
    val bodyPartScores: LiveData<Map<String, Double>> = _bodyPartScores

    private val _bodyPartColors = MutableLiveData<Map<String, String>>(emptyMap())
    val bodyPartColors: LiveData<Map<String, String>> = _bodyPartColors

    private var currentRomSessionId: String? = null
    private var isFetching = false



    fun getBodyPartText(bodyPart: String): String {
        return if (_highlightedBodyParts.value?.contains(bodyPart) == true) {
            getInitialsForBodyPart(bodyPart)
        } else ""
    }

    fun isBodyPartHighlighted(bodyPart: String): Boolean {
        return _highlightedBodyParts.value?.contains(bodyPart) == true
    }

    fun getInitialsForBodyPart(bodyPart: String): String {
        return when (bodyPart) {
            "leftShoulder" -> "LS"
            "rightShoulder" -> "RS"
            "leftElbow" -> "LE"
            "rightElbow" -> "RE"
            "leftHip" -> "LH"
            "rightHip" -> "RH"
            "leftKnee" -> "LK"
            "rightKnee" -> "RK"
            "leftWrist" -> "LW"
            "rightWrist" -> "RW"
            "neck" -> "N"
            "spine" -> "S"
            else -> ""
        }
    }


    fun setDaumSum(daumSum: DaumSum) {
        _daumSum.value = daumSum
        processBodyPartHighlighting(daumSum)
        daumSum.createdAt?.let { _selectedDate.value = formatDate(it) }
    }

    private fun formatDate(dateString: String): String {
        return try {
            val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            input.timeZone = TimeZone.getTimeZone("UTC")
            val output = SimpleDateFormat("MMMM d, yyyy, hh:mm a", Locale.getDefault())
            output.format(input.parse(dateString)!!)
        } catch (e: Exception) {
            dateString
        }
    }


    private fun isSideSpecifiedInName(name: String?): Boolean {
        if (name.isNullOrBlank()) return false
        return name.contains("left", true) || name.contains("right", true)
    }

    private fun calculateScoreForSide(
        result: ResultSum,
        parent: RomPatientResultSum,
        side: String?
    ): Double {

        val value = extractValueForExercise(parent, side, result.value) ?: 0.0
        val normal = result.normal ?: 0.0

        val percentage = if (normal == 0.0) {
            max(100.0 - value, 0.0)
        } else {
            (value.toDouble() / normal.toDouble()) * 100.0
        }

        return percentage.coerceIn(0.0, 100.0)
    }

    private fun getColorForScore(score: Double): String {
        return when {
            score >= 75 -> "#52C41A"
            score >= 40 -> "#FAAD14"
            else -> "#D9363E"
        }
    }


    private fun processBodyPartHighlighting(daumSum: DaumSum) {

        val exerciseScores = mutableMapOf<String, MutableList<Double>>()

        daumSum.romPatientResults?.forEach { patientResult ->
            patientResult.results?.forEach { result ->

                val exerciseId = result.romProgramExerciseId ?: return@forEach
                val exerciseName =
                    result.romProgramExercise?.strapiOmniRomExercise?.name

                val nameHasSide = isSideSpecifiedInName(exerciseName)

                val lrFromPt = patientResult.validatedValuePt?.asLRValueOrNull()
                val lrFromVal = patientResult.validatedValue?.asLRValueOrNull()

                val hasLeft = lrFromPt?.left != null || lrFromVal?.left != null
                val hasRight = lrFromPt?.right != null || lrFromVal?.right != null

                if ((hasLeft || hasRight) && !nameHasSide) {

                    if (hasRight) {
                        val rightScore =
                            calculateScoreForSide(result, patientResult, "right")
                        exerciseScores.getOrPut("${exerciseId}_right") { mutableListOf() }
                            .add(rightScore)
                    }

                    if (hasLeft) {
                        val leftScore =
                            calculateScoreForSide(result, patientResult, "left")
                        exerciseScores.getOrPut("${exerciseId}_left") { mutableListOf() }
                            .add(leftScore)
                    }

                } else {
                    val score =
                        calculateScoreForSide(result, patientResult, exerciseName)
                    exerciseScores.getOrPut(exerciseId) { mutableListOf() }
                        .add(score)
                }
            }
        }

        val bodyPartScoresMap = mutableMapOf<String, MutableList<Double>>()

        daumSum.romProgram?.exercises?.forEach { exercise ->
            val exerciseId = exercise.id ?: return@forEach
            val name = exercise.strapiOmniRomExercise?.name?.lowercase() ?: return@forEach

            val scores = exerciseScores.filterKeys {
                it.startsWith(exerciseId)
            }.values.flatten()

            val bodyPart = when {
                // Neck & spine
                name.contains("neck") -> "neck"
                name.contains("spine") || name.contains("lumbar") -> "spine"

                // Shoulders
                name.contains("left shoulder") -> "leftShoulder"
                name.contains("right shoulder") -> "rightShoulder"

                // Elbows
                name.contains("left elbow") -> "leftElbow"
                name.contains("right elbow") -> "rightElbow"

                // Wrists
                name.contains("left wrist") -> "leftWrist"
                name.contains("right wrist") -> "rightWrist"

                // Hips
                name.contains("left hip") -> "leftHip"
                name.contains("right hip") -> "rightHip"

                // Knees
                name.contains("left knee") -> "leftKnee"
                name.contains("right knee") -> "rightKnee"

                else -> null
            }


            bodyPart?.let {
                scores.forEach { score ->
                    bodyPartScoresMap.getOrPut(it) { mutableListOf() }.add(score)
                }
            }
        }

        val finalScores = mutableMapOf<String, Double>()
        val finalColors = mutableMapOf<String, String>()
        val highlighted = mutableSetOf<String>()

        bodyPartScoresMap.forEach { (bodyPart, scores) ->
            if (scores.isNotEmpty()) {
                val avg = scores.average()
                finalScores[bodyPart] = avg
                finalColors[bodyPart] = getColorForScore(avg)
                highlighted.add(bodyPart)
            }
        }

        _highlightedBodyParts.value = highlighted
        _bodyPartScores.value = finalScores
        _bodyPartColors.value = finalColors
    }



    fun fetchRomSessionData(romSessionId: String) {
        if (currentRomSessionId == romSessionId && _daumSum.value != null) return
        if (isFetching) return

        currentRomSessionId = romSessionId
        isFetching = true
        showProgress()

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = makeApiCall {
                    commonRepository.getOmniRomSelectedSession(romSessionId)
                }
                withContext(Dispatchers.Main) {
                    when (response) {
                        is ApiResponse.Success -> {
                            response.data?.let { setDaumSum(it) }
                                ?: hideProgressAndShowMsg("No data found")
                        }
                        is ApiResponse.Error -> {
                            hideProgressAndShowMsg(response.message)
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    hideProgressAndShowMsg(e.message ?: "Error")
                }
            } finally {
                isFetching = false
                hideProgress()
            }
        }
    }
}

