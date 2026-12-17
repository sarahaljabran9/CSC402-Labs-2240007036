package com.example.lab5mobile.navigation

import kotlinx.serialization.Serializable

// Guided Tasks Routes (CourseApp)
@Serializable
object Home

@Serializable
object CourseList

@Serializable
data class CourseDetail(val code: String)

// Individual Assignment Routes (StudyPlannerApp)
@Serializable
object PlannerHome

@Serializable
data class TaskDetail(val title: String)
