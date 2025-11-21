package com.dayron.filmgrade.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dayron.filmgrade.R
import com.dayron.filmgrade.ui.viewmodels.FilmGradesViewModel

@Composable
fun FilmGradesEditScreen(
    onNextButtonClicked: () -> Unit,
    modifier: Modifier = Modifier,
    filmGradesViewModel: FilmGradesViewModel = viewModel(),
    backNavigation: () -> Unit,
    filmId: Int? = 0
) {
    // Use LaunchedEffect to load the tip when the screen is first displayed
    LaunchedEffect(filmId) {
        if (filmId != null && filmId != 0) { // Assuming 0 is not a valid ID
            filmGradesViewModel.loadFilmById(filmId)
        } else {
            filmGradesViewModel.resetFilm() // Optional: Clear fields for a new tip
        }
    }
    val filmGradesUiState by filmGradesViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(horizontal = 40.dp)
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.calculate_grade),
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .padding(bottom = 16.dp, top = 40.dp)
                .align(alignment = Alignment.Start)
        )
        EditNumberField(
            value = filmGradesUiState.filmName,
            onValueChanged = { filmGradesViewModel.updateFilmName(it) },
            modifier = Modifier
                .padding(bottom = dimensionResource(id = R.dimen.padding_small))
                .clip(MaterialTheme.shapes.small)
                .fillMaxWidth(),
            label = R.string.film_name,
            icono = R.drawable.ic_launcher_foreground,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
        )
        EditNumberField(
            value = filmGradesUiState.gradeInput,
            onValueChanged = { filmGradesViewModel.updateGradeInput(it) },
            modifier = Modifier
                .padding(bottom = 32.dp)
                .fillMaxWidth(),
            label = R.string.medium_grade,
            icono = R.drawable.ic_launcher_foreground,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        )
        Text(
            text = stringResource(R.string.grade_result, filmGradesUiState.totalGrade),
            style = MaterialTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(30.dp))
        Button(
            onClick = onNextButtonClicked,
        ) {
            // Change button text based on whether it's a new tip or an edit
            val buttonText = if (filmId != null && filmId != 0) {
                stringResource(R.string.update)
            } else {
                stringResource(R.string.save)
            }
            Text(buttonText)
        }
        if (filmId != null && filmId != 0) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = {
                    filmGradesViewModel.deleteFilm()
                    backNavigation()
                },
                modifier = Modifier,
            ) {
                Text(stringResource(R.string.delete))
            }
        }
    }
}

@Composable
fun RoundTheTipRow(
    roundUp: Boolean,
    onRoundUpChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(R.string.round_up_tip))
        Switch(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End),
            checked = roundUp,
            onCheckedChange = onRoundUpChanged
        )
    }
}

@Composable
fun EditNumberField(
    @StringRes label: Int,
    value: String,
    onValueChanged: (String) -> Unit,
    @DrawableRes icono: Int,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions
) {
    TextField(
        value = value,
        singleLine = true,
        modifier = modifier,
        onValueChange = onValueChanged,
        textStyle = MaterialTheme.typography.displaySmall,
        label = {
            Text(
                stringResource(label),
                style = MaterialTheme.typography.displaySmall
            )
        },
        leadingIcon = {
            Image(
                painter = painterResource(id = icono),
                contentDescription = "money",
                modifier = Modifier.size(30.dp),
                contentScale = ContentScale.Fit
            )
        },
        keyboardOptions = keyboardOptions
    )
}