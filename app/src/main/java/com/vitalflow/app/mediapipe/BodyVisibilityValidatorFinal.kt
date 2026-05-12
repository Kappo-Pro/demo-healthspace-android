package com.vitalflow.app.mediapipe

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.abs

object BodyVisibilityValidatorFinal {

    fun isBodyVisibleAndNotBlocked(
        landmarks: List<NormalizedLandmark>,
        expectedView: String?
    ): Boolean {

        if (landmarks.size < 33) return false

        fun p(i: Int): Float = landmarks[i].presence().orElse(0f)
        fun x(i: Int): Float = landmarks[i].x()
        fun y(i: Int): Float = landmarks[i].y()

        val CONF = 0.5f

        val NOSE = 0
        val L_SHOULDER = 11
        val R_SHOULDER = 12
        val L_HIP = 23
        val R_HIP = 24
        val L_KNEE = 25
        val R_KNEE = 26
        val L_ANKLE = 27
        val R_ANKLE = 28

        val view = expectedView?.uppercase()

        // ---- BASIC VISIBILITY ----
        if (p(NOSE) < CONF && p(L_SHOULDER) < CONF && p(R_SHOULDER) < CONF) return false
        if (p(L_HIP) < CONF && p(R_HIP) < CONF) return false

        // ---- SELECT LEG CHAIN BASED ON VIEW ----
        val useLeft = view == "LEFT"
        val useRight = view == "RIGHT"

        val hip = when {
            useLeft -> L_HIP
            useRight -> R_HIP
            p(L_HIP) > p(R_HIP) -> L_HIP
            else -> R_HIP
        }

        val knee = if (hip == L_HIP) L_KNEE else R_KNEE
        val ankle = if (hip == L_HIP) L_ANKLE else R_ANKLE

        // ---- REQUIRED LEG JOINTS ----
        if (p(hip) < CONF || p(knee) < CONF || p(ankle) < CONF) return false

        val noseY = y(NOSE)
        val hipY = y(hip)
        val kneeY = y(knee)
        val ankleY = y(ankle)

        // ---- ORDER CHECK ----
        if (!(noseY < hipY && hipY < kneeY && kneeY < ankleY)) return false

        // ---- BODY HEIGHT CHECK ----
        val fullHeight = ankleY - noseY
        if (fullHeight < 0.45f) return false   // body must occupy screen vertically

        // ---- LEG PROPORTION CHECK ----
        val thigh = kneeY - hipY
        val shin = ankleY - kneeY

        // These collapse when legs are hidden by obstacle
        if (thigh < 0.08f || shin < 0.08f) return false

        // ---- LEG VS TORSO RATIO ----
        val torso = hipY - noseY
        val leg = ankleY - hipY

        if (leg < torso * 0.9f) return false

        // ---- FRONT/BACK WIDTH CHECK ----
        if (view != "LEFT" && view != "RIGHT") {
            val ankleDist = abs(x(L_ANKLE) - x(R_ANKLE))
            if (ankleDist < 0.03f) return false
        }

        // ---- CONFIDENCE STABILITY ----
        val avg = listOf(hip, knee, ankle).map { p(it) }.average()
        if (avg < 0.6) return false

        return true
    }
}
