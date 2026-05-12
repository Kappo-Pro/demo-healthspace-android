package com.vitalflow.app.ui.home.omnirom.postureanalysis

import android.util.Log
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import kotlin.math.abs

class PostureAnalysisLeftAndRightSideValidatorFinal(
    private val isFrontCamera: Boolean
) {

    enum class Facing {
        LEFT, RIGHT, FRONT
    }

    private var stableFacing: Facing = Facing.FRONT
    private var stableCount = 0

    private val STABLE_FRAMES = 6

    fun reset() {
        stableFacing = Facing.FRONT
        stableCount = 0
    }

    fun update(result: PoseLandmarkerResult): Facing {
        val raw = detectHybrid(result)
        val facing = normalize(raw)

        if (facing == stableFacing) {
            stableCount++
        } else {
            stableFacing = facing
            stableCount = 1
        }

        return if (stableCount >= STABLE_FRAMES) stableFacing else Facing.FRONT
    }

    // ------------------------------------------------------

    private fun detectHybrid(result: PoseLandmarkerResult): Facing {


        val lm = result.landmarks().firstOrNull() ?: return Facing.FRONT
        if (lm.size < 25) return Facing.FRONT

        val lS = lm[11]
        val rS = lm[12]
        val lH = lm[23]
        val rH = lm[24]

        // ----------- 1️⃣ X projection test -----------
        val shoulderWidth = abs(lS.x() - rS.x())

        // When side-facing, shoulders collapse horizontally
        val xScore = if (shoulderWidth < 0.20f) 1 else 0

        // ----------- 2️⃣ Z depth test -----------
        val dz = lS.z() - rS.z()
        val zFacing = when {
            abs(dz) > 0.08f -> if (dz > 0) Facing.LEFT else Facing.RIGHT
            else -> Facing.FRONT
        }

        // ----------- 3️⃣ Visibility test -----------
        fun p(i: Int) = lm[i].presence().orElse(0f)

        val leftVis = (p(11) + p(23)) / 2f
        val rightVis = (p(12) + p(24)) / 2f
        val visDiff = rightVis - leftVis

        val visFacing = when {
            abs(visDiff) > 0.12f -> if (visDiff > 0) Facing.LEFT else Facing.RIGHT
            else -> Facing.FRONT
        }

        // ----------- 4️⃣ Voting system -----------
        var leftVotes = 0
        var rightVotes = 0

        if (xScore == 1) {
            // collapsed shoulders → must be side
            if (dz > 0) leftVotes++ else rightVotes++
        }

        if (zFacing == Facing.LEFT) leftVotes++
        if (zFacing == Facing.RIGHT) rightVotes++

        if (visFacing == Facing.LEFT) leftVotes++
        if (visFacing == Facing.RIGHT) rightVotes++

       Log.d("SIDE_DEBUG_VALUES",
            "shoulderWidth=$shoulderWidth dz=$dz visDiff=$visDiff"
        )

        // ----------- 5️⃣ Final decision -----------
        return when {
            leftVotes >= 2 -> Facing.LEFT
            rightVotes >= 2 -> Facing.RIGHT
            else -> Facing.FRONT
        }
    }

    private fun normalize(raw: Facing): Facing {
        if (!isFrontCamera) return raw

        return when (raw) {
            Facing.LEFT -> Facing.RIGHT
            Facing.RIGHT -> Facing.LEFT
            Facing.FRONT -> Facing.FRONT
        }
    }
}




