package com.example.lab4.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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

// Task 2.4 - Attendance UI State
data class AttendanceUiState(
    val sessionTitle: String = "",
    val checkedInCount: Int = 0,
    val isCheckedIn: Boolean = false
)

// Task 3.1 - Stateless Composable
@Composable
fun AttendanceScreen(
    uiState: AttendanceUiState,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = uiState.sessionTitle,
            style = MaterialTheme.typography.headlineMedium
        )
        // TODO 1: show the count, e.g. Checked in: 12
        Text(
            text = "Checked in: ${uiState.checkedInCount}",
            style = MaterialTheme.typography.bodyLarge
        )
        // TODO 2: a Button that reports the tap, and that switches off once this student has checked in
        Button(
            onClick = onCheckIn,
            enabled = !uiState.isCheckedIn
        ) {
            Text(if (uiState.isCheckedIn) "Checked In" else "Check In")
        }
    }
}

// Task 4.1 - Stateful Route
@Composable
fun AttendanceRoute(
    modifier: Modifier = Modifier
) {
    var uiState by remember {
        mutableStateOf(AttendanceUiState("CSC 402 - Week 4", 12))
    }

    AttendanceScreen(
        uiState = uiState,
        onCheckIn = {
            uiState = uiState.copy(
                checkedInCount = uiState.checkedInCount + 1,
                isCheckedIn = true
            )
        },
        modifier = modifier
    )
}

// Task 3.2 - Preview 1: Not checked in yet
@Preview(showBackground = true, name = "Not checked in yet")
@Composable
private fun AttendanceScreenPreview() {
    Lab4Theme {
        AttendanceScreen(
            uiState = AttendanceUiState("CSC 402 - Week 4", 12, false),
            onCheckIn = {}
        )
    }
}

// Task 3.4 - Preview 2: Already checked in
@Preview(showBackground = true, name = "Already checked in")
@Composable
private fun AttendanceScreenAlreadyCheckedInPreview() {
    Lab4Theme {
        AttendanceScreen(
            uiState = AttendanceUiState("CSC 402 - Week 4", 13, true),
            onCheckIn = {}
        )
    }
}
