package sa.edu.iau.cshj.studyplanner.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import sa.edu.iau.cshj.studyplanner.model.StudyTask
import sa.edu.iau.cshj.studyplanner.ui.components.TaskItem

// ------------ Planner Home ------------

data class PlannerUiState(
    val tasks: List<StudyTask> = emptyList()
)

@Composable
fun PlannerHomeScreen(
    uiState: PlannerUiState,
    onTaskClick: (Int) -> Unit,
    onDoneChange: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalTasks = uiState.tasks.size
    val completedTasks = uiState.tasks.count { it.isDone }
    val progressText = "$completedTasks of $totalTasks done"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Study Planner", style = MaterialTheme.typography.headlineMedium)
        Text("Greeting, Student!", style = MaterialTheme.typography.titleMedium)
        Text("Progress: $progressText", style = MaterialTheme.typography.bodyLarge)

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = uiState.tasks,
                key = { it.id }
            ) { task ->
                TaskItem(
                    task = task,
                    onTaskClick = onTaskClick,
                    onDoneChange = onDoneChange
                )
            }
        }
    }
}

val initialSampleTasks = listOf(
    StudyTask(1, "Review Jetpack Compose", "CSC 402", isDone = false),
    StudyTask(2, "Complete Lab 7", "CSC 402", isDone = false),
    StudyTask(3, "Study Image Processing", "Image Processing", isDone = true),
    StudyTask(4, "Review Database Concepts", "Database Systems", isDone = true),
    StudyTask(5, "Prepare Project Presentation", "Graduation Project", isDone = false)
)

val StudyTaskListSaver = listSaver<List<StudyTask>, Any>(
    save = { list ->
        list.flatMap { listOf(it.id, it.title, it.course, it.isDone) }
    },
    restore = { flatList ->
        flatList.chunked(4).map { chunk ->
            StudyTask(
                id = chunk[0] as Int,
                title = chunk[1] as String,
                course = chunk[2] as String,
                isDone = chunk[3] as Boolean
            )
        }
    }
)

@Composable
fun PlannerHomeRoute(
    onTaskClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var tasks by rememberSaveable(stateSaver = StudyTaskListSaver) {
        mutableStateOf(initialSampleTasks)
    }

    PlannerHomeScreen(
        uiState = PlannerUiState(tasks = tasks),
        onTaskClick = onTaskClick,
        onDoneChange = { id, checked ->
            tasks = tasks.map { task ->
                if (task.id == id) {
                    task.copy(isDone = checked)
                } else {
                    task
                }
            }
        },
        modifier = modifier
    )
}

// ------------ Task Detail ------------

data class TaskDetailUiState(
    val task: StudyTask? = null
)

@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onShareClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val task = uiState.task
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (task != null) {
            Text(task.title, style = MaterialTheme.typography.headlineMedium)
            Text("Course: ${task.course}", style = MaterialTheme.typography.titleMedium)
            Text(
                "Status: ${if (task.isDone) "Completed" else "In Progress"}",
                style = MaterialTheme.typography.bodyLarge
            )
            Button(onClick = onShareClick) {
                Text("Share")
            }
        } else {
            Text("Task not found", style = MaterialTheme.typography.headlineSmall)
        }
        OutlinedButton(onClick = onBackClick) {
            Text("Back")
        }
    }
}

@Composable
fun TaskDetailRoute(
    task: StudyTask?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    TaskDetailScreen(
        uiState = TaskDetailUiState(task = task),
        onShareClick = {
            if (task != null) {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    putExtra(Intent.EXTRA_TEXT, "Today I'm studying: ${task.title} (${task.course})")
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share via"))
            }
        },
        onBackClick = onBackClick,
        modifier = modifier
    )
}

// ------------ Previews ------------

// Preview 3: PlannerHomeScreen with five sample tasks
@Preview(showBackground = true, name = "PlannerHome Five Tasks")
@Composable
fun PlannerHomeFiveTasksPreview() {
    MaterialTheme {
        PlannerHomeScreen(
            uiState = PlannerUiState(tasks = initialSampleTasks),
            onTaskClick = {},
            onDoneChange = { _, _ -> }
        )
    }
}
