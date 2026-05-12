package com.vitalflow.app.mediapipe

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.abs
//
//object BodyVisibilityValidator {
//
//    fun isBodyVisibleAndNotBlocked(
//        landmarks: List<NormalizedLandmark>,
//        expectedView: String?
//    ): Boolean {
//
//        if (landmarks.size < 33) return false
//
//        fun p(i: Int): Float = landmarks[i].presence().orElse(0f)
//        fun x(i: Int): Float = landmarks[i].x()
//        fun y(i: Int): Float = landmarks[i].y()
//        fun z(i: Int): Float = landmarks[i].z()
//
//        val CONF = 0.5f
//
//        val NOSE = 0
//        val L_SHOULDER = 11
//        val R_SHOULDER = 12
//        val L_HIP = 23
//        val R_HIP = 24
//        val L_KNEE = 25
//        val R_KNEE = 26
//        val L_ANKLE = 27
//        val R_ANKLE = 28
//
//        val view = expectedView?.uppercase()
//
//        // ---- BASIC VISIBILITY ----
//        if (p(NOSE) < CONF && p(L_SHOULDER) < CONF && p(R_SHOULDER) < CONF) return false
//        if (p(L_HIP) < CONF && p(R_HIP) < CONF) return false
//
//        // ---- SELECT LEG CHAIN ----
//        val useLeft = view == "LEFT"
//        val useRight = view == "RIGHT"
//
//        val hip = when {
//            useLeft -> L_HIP
//            useRight -> R_HIP
//            p(L_HIP) > p(R_HIP) -> L_HIP
//            else -> R_HIP
//        }
//
//        val knee = if (hip == L_HIP) L_KNEE else R_KNEE
//        val ankle = if (hip == L_HIP) L_ANKLE else R_ANKLE
//
//        // ---- REQUIRED LEG JOINTS ----
//        if (p(hip) < CONF || p(knee) < CONF || p(ankle) < CONF) return false
//
//        val noseY = y(NOSE)
//        val hipY = y(hip)
//        val kneeY = y(knee)
//        val ankleY = y(ankle)
//
//        // ---- ORDER CHECK ----
//        if (!(noseY < hipY && hipY < kneeY && kneeY < ankleY)) return false
//
//        // ---- BODY HEIGHT CHECK ----
//        val fullHeight = ankleY - noseY
//        if (fullHeight < 0.45f) return false
//
//        // ---- LEG PROPORTION CHECK ----
//        val thigh = kneeY - hipY
//        val shin = ankleY - kneeY
//        if (thigh < 0.08f || shin < 0.08f) return false
//
//        // ---- LEG VS TORSO RATIO ----
//        val torso = hipY - noseY
//        val leg = ankleY - hipY
//        if (leg < torso * 0.9f) return false
//
//        // ---- FRONT/BACK WIDTH CHECK ----
//        if (view != "LEFT" && view != "RIGHT") {
//            val ankleDist = abs(x(L_ANKLE) - x(R_ANKLE))
//            if (ankleDist < 0.03f) return false
//        }
//
//        // ---- CONFIDENCE STABILITY ----
//        val hipP = p(hip)
//        val kneeP = p(knee)
//        val ankleP = p(ankle)
//        val avg = (hipP + kneeP + ankleP) / 3f
//        if (avg < 0.6f) return false
//
//        // ======================================================
//        // 🔥 NEW: OCCLUSION DETECTION (CHAIR / TABLE / BED etc)
//        // ======================================================
//
//        // ---- 1. DEPTH (Z) JUMP CHECK ----
//        val hipZ = z(hip)
//        val kneeZ = z(knee)
//        val ankleZ = z(ankle)
//
//        val kneeDepthDiff = abs(kneeZ - hipZ)
//        val ankleDepthDiff = abs(ankleZ - hipZ)
//
//        // If legs go suddenly backward → likely occluded
//        if (kneeDepthDiff > 0.25f || ankleDepthDiff > 0.35f) return false
//
//        // ---- 2. LEG SCREEN COMPRESSION CHECK ----
//        val legScreenSize = ankleY - hipY
//
//        // If leg is suspiciously short relative to body → probably blocked
//        if (legScreenSize < fullHeight * 0.38f) return false
//
//        // ---- 3. CONFIDENCE GRADIENT CHECK ----
//        // Occluded legs usually: hip confident, ankle weak
//        if ((hipP - kneeP) > 0.25f || (hipP - ankleP) > 0.35f) return false
//
//        // ---- 4. BONE STRAIGHTNESS CHECK (hallucinated vertical leg) ----
//        val dx1 = abs(x(knee) - x(hip))
//        val dx2 = abs(x(ankle) - x(knee))
//
//        // If leg is too perfectly vertical AND short → hallucination
//        if (dx1 < 0.01f && dx2 < 0.01f && legScreenSize < fullHeight * 0.45f) return false
//
//        return true
//    }
//}

object BodyVisibilityValidator {

    fun isBodyVisibleAndNotBlocked(
        landmarks: List<NormalizedLandmark>,
        expectedView: String?
    ): Boolean {

        if (landmarks.size < 33) return false

        fun p(i: Int): Float = landmarks[i].presence().orElse(0f)
        fun x(i: Int): Float = landmarks[i].x()
        fun y(i: Int): Float = landmarks[i].y()
        fun z(i: Int): Float = landmarks[i].z()

        val NOSE = 0
        val L_SHOULDER = 11
        val R_SHOULDER = 12
        val L_HIP = 23
        val R_HIP = 24
        val L_KNEE = 25
        val R_KNEE = 26
        val L_ANKLE = 27
        val R_ANKLE = 28
        val L_HEEL = 29
        val R_HEEL = 30
        val L_FOOT = 31
        val R_FOOT = 32

        val view = expectedView?.uppercase()

        // =====================================================
        // 🔒 HARD GATES (if any fails → immediately false)
        // =====================================================

        // 1. Head + Hip must exist
        if (p(NOSE) < 0.5f) return false
        if (p(L_HIP) < 0.5f && p(R_HIP) < 0.5f) return false

        // 2. Some foot / ankle must exist
        val footP = listOf(L_ANKLE, R_ANKLE, L_HEEL, R_HEEL, L_FOOT, R_FOOT)
            .maxOf { p(it) }
        if (footP < 0.5f) return false

        // 3. Select leg
        val hip = when {
            view == "LEFT" -> L_HIP
            view == "RIGHT" -> R_HIP
            p(L_HIP) > p(R_HIP) -> L_HIP
            else -> R_HIP
        }
        val knee = if (hip == L_HIP) L_KNEE else R_KNEE
        val ankle = if (hip == L_HIP) L_ANKLE else R_ANKLE

        val noseY = y(NOSE)
        val hipY = y(hip)
        val kneeY = y(knee)
        val ankleY = y(ankle)

        // 4. Y order must be correct
        if (!(noseY < hipY && hipY < kneeY && kneeY < ankleY)) return false

        // 5. Body must occupy enough vertical space
        val fullHeight = ankleY - noseY
        if (fullHeight < 0.45f) return false

        // 6. Leg must not be too small
        val leg = ankleY - hipY
        if (leg < fullHeight * 0.38f) return false

        // =====================================================
        // 🧠 SOFT SCORING (robust across devices)
        // =====================================================

        var score = 0

        // Confidence quality
        val hipP = p(hip)
        val kneeP = p(knee)
        val ankleP = p(ankle)
        val avgP = (hipP + kneeP + ankleP) / 3f
        if (avgP > 0.6f) score += 2
        if (avgP > 0.75f) score += 2

        // Leg vs torso
        val torso = hipY - noseY
        if (leg > torso * 0.8f) score += 2
        if (leg > torso * 1.0f) score += 2

        // Depth sanity (soft)
        val dzKnee = kotlin.math.abs(z(knee) - z(hip))
        val dzAnkle = kotlin.math.abs(z(ankle) - z(hip))
        if (dzKnee < 0.4f) score += 1
        if (dzAnkle < 0.6f) score += 1

        // Penalty: confidence collapses down the leg
        if (hipP - ankleP > 0.4f) score -= 2

        // =====================================================
        // ✅ FINAL DECISION
        // =====================================================

        // Typical good full-body score: 6–10
        return score >= 6
    }
}


