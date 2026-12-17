package com.example.lab4.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab4.ui.theme.Lab4Theme

// P1.3: Data class holding state with immutable val and defaults
data class PlannerUiState(
    val studentName: String = "Sara",
    val totalTasks: Int = 7,
    val completedTasks: Int = 3
)

// P1.4: Stateless Composable
@Composable
fun PlannerHomeScreen(
    uiState: PlannerUiState,
    onTaskCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAllDone = uiState.completedTasks >= uiState.totalTasks
    val progress = if (uiState.totalTasks > 0) {
        uiState.completedTasks.toFloat() / uiState.totalTasks.toFloat()
    } else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Welcome, ${uiState.studentName}!",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Study Progress",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${uiState.completedTasks} of ${uiState.totalTasks} done",
                    style = MaterialTheme.typography.bodyLarge
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onTaskCompleted,
            enabled = !isAllDone
        ) {
            Text(if (isAllDone) "All Tasks Completed!" else "Complete Next Task")
        }
    }
}

// P1.6: Route composable holding state
@Composable
fun PlannerHomeRoute(
    modifier: Modifier = Modifier
) {
    var uiState by remember {
        mutableStateOf(PlannerUiState())
    }

    PlannerHomeScreen(
        uiState = uiState,
        onTaskCompleted = {
            if (uiState.completedTasks < uiState.totalTasks) {
                uiState = uiState.copy(
                    completedTasks = uiState.completedTasks + 1
                )
            }
        },
        modifier = modifier
    )
}

// P1.5: Preview 1 - Nothing done yet
@Preview(showBackground = true, name = "Nothing Done Yet")
@Composable
private fun PlannerHomeScreenNothingDonePreview() {
    Lab4Theme {
        PlannerHomeScreen(
            uiState = PlannerUiState(
                studentName = "Sara",
                totalTasks = 5,
                completedTasks = 0
            ),
            onTaskCompleted = {}
        )
    }
}

// P1.5: Preview 2 - Everything done
@Preview(showBackground = true, name = "Everything Done")
@Composable
private fun PlannerHomeScreenAllDonePreview() {
    Lab4Theme {
        PlannerHomeScreen(
            uiState = PlannerUiState(
                studentName = "Sara",
                totalTasks = 5,
                completedTasks = 5
            ),
            onTaskCompleted = {}
        )
    }
}
