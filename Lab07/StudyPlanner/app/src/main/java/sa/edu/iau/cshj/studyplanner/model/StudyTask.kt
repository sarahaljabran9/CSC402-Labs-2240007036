package sa.edu.iau.cshj.studyplanner.model

import kotlinx.serialization.Serializable

@Serializable
data class StudyTask(
    val id: Int,
    val title: String,
    val course: String,
    val isDone: Boolean = false
)
