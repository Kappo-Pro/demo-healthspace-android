package com.vitalflow.app.mediapipe

import com.vitalflow.app.data.model.response.PointsToValidatePosition2Sum
import com.vitalflow.app.ui.home.omnirom.screenshot.ExpandedScreenshotViewModel

object LandmarkFilter {

    /**
     * Replaces all non-used landmarks with invalid coordinates
     * so ScreenshotOverlayView will automatically ignore them.
     */
    fun filterCoordinatesForExercise(
        original: List<ExpandedScreenshotViewModel.Coordinate>,
        allowedIndices: Set<Int>
    ): List<ExpandedScreenshotViewModel.Coordinate> {

        return original.mapIndexed { index, coord ->
            if (index in allowedIndices) {
                coord
            } else {
                ExpandedScreenshotViewModel.Coordinate(
                    x = null,
                    y = null,
                    z = null,
                    visibility = 0f,
                    visible = false
                )
            }
        }
    }

    /**
     * Builds allowed landmark indices from Strapi exercise config
     */
    fun buildAllowedIndices(
        validate: PointsToValidatePosition2Sum?
    ): Set<Int> {

        val allowed = mutableSetOf<Int>()

        fun add(value: Long?) {
            value?.let { allowed.add(it.toInt()) }
        }

        // From pointsToValidatePosition
        validate?.let {
            add(it.a?.value)
            add(it.b?.value)
            add(it.c?.value)
        }
        return allowed
    }
}

