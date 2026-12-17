package sa.edu.iau.cshj.lab07.ui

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import sa.edu.iau.cshj.lab07.ui.components.StarRating

data class CourseRatingUiState(
    val code: String = "",
    val stars: Float = 0f
)

@Composable
fun CourseRatingScreen(
    uiState: CourseRatingUiState,
    onStarsChange: (Float) -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Rate ${uiState.code}",
            style = MaterialTheme.typography.headlineMedium
        )
        StarRating(
            stars = uiState.stars,
            onStarsChange = onStarsChange
        )
        Text(
            text = "You gave ${uiState.stars} stars",
            style = MaterialTheme.typography.bodyLarge
        )
        Button(onClick = onResetClick) {
            Text("Reset")
        }
    }
}

@Composable
fun CourseRatingRoute(
    code: String,
    modifier: Modifier = Modifier
) {
    var stars by rememberSaveable {
        mutableStateOf(0f)
    }

    CourseRatingScreen(
        uiState = CourseRatingUiState(code = code, stars = stars),
        onStarsChange = { newRating -> stars = newRating },
        onResetClick = { stars = 0f },
        modifier = modifier
    )
}
