package com.dayron.filmgrade.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dayron.filmgrade.R
import com.dayron.filmgrade.data.Film
import com.dayron.filmgrade.ui.viewmodels.StartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilmGradesStartScreen(
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    startViewModel: StartViewModel = viewModel(),
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val uiState by startViewModel.uiState.collectAsState()
    val filmList = uiState.itemList

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        if (filmList.isEmpty()) {
            Text(
                text = stringResource(R.string.no_films_descritpion),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(contentPadding),
            )
        } else {
            FilmList(
                filmList = filmList,
                onItemClick = { onItemClick(it.id) },
                contentPadding = contentPadding,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }
}

@Composable
fun FilmList(
    filmList: List<Film>,
    onItemClick: (Film) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding
    ) {
        items(items = filmList, key = { it.id }) { film ->
            FilmItem(film = film,
                modifier = Modifier
                    .padding(6.dp)
                    .clickable { onItemClick(film) })
        }
    }
}

@Composable
fun FilmItem(
    film: Film,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.film_name)  + ": " + film.filmName,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.medium_grade, film.grade),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}