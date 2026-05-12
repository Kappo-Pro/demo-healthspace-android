package com.vitalflow.app.ui.home.intake

import com.vitalflow.app.data.model.response.FunctionalGoalsResponse

object OfflineFunctionalGoalsProvider {


    fun getStaticGoals(): List<FunctionalGoalsResponse> {
        return listOf(
            FunctionalGoalsResponse(
                functionalGoalId = 1,
                title = "Managing Discomfort",
                description = "<p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31);\">Managing Discomfort</span></p><p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31);\">\uFEFFEase discomfort with rest, breathing, or movement to reduce stress and feel better</span></p>"
            ),
            FunctionalGoalsResponse(
                functionalGoalId = 2,
                title = "Functional Independence & Daily Living",
                description = "<p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31)\">Functional Independence &amp Daily Living</span></p><p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31)\">\uFEFFRestore ROM, Strength, and Endurance Post-Injury, Pre/Post-Surgical Rehabilitation</span></p>"
            ),
            FunctionalGoalsResponse(
                functionalGoalId = 6,
                title = "Performance Enhancement",
                description = "<p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31);\">Performance Enhancement</span></p><p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31);\">\uFEFFInjury Prevention, Sports-Specific Training &amp; Performance Optimization</span></p>"
            ),
            FunctionalGoalsResponse(
                functionalGoalId = 7,
                title = "Injury Prevention",
                description = "<p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31)\">Injury Prevention</span></p><p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31)\">\uFEFFImprove strength, flexibility, balance, and movement control</span></p>"
            ),
            FunctionalGoalsResponse(
                functionalGoalId = 10,
                title = "Holistic Well-being & Quality of Life",
                description = "<p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31)\">Holistic Well-being &amp Quality of Life</span></p><p><span class=\"ql-font-monospace\" style=\"color: rgb(31, 31, 31)\">\uFEFFImprove Overall Wellness &amp Stress Management, Enhance Quality of Life, Improve Cardiovascular and Respiratory Function, Weight Management</span></p>"
            )
        )
    }
}
