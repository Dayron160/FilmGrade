package com.dayron.filmgrade.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dayron.filmgrade.R
import com.dayron.filmgrade.ui.viewmodels.StartViewModel
import com.dayron.filmgrade.ui.viewmodels.FilmGradesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilmGradesTopBar(
    currentScreen: Routes,
    canNavigateBack: Boolean,
    modifier: Modifier = Modifier,
    navigateUp: () -> Unit = {},
) {
    TopAppBar(
        title = { Text(stringResource(currentScreen.title)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        }
    )
}

@Composable
fun FilmGradesLayout(
    filmGradesViewModel: FilmGradesViewModel = viewModel(),
    startViewModel: StartViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    // Get current back stack entry
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Get the name of the current screen
    // Resolve a route string for the current entry (may include concrete id like "EditTip/3")
    val currentRoute = backStackEntry?.destination?.route ?: Routes.Start.route

    // Map the route string to our Routes enum, handling both plain and "withArg" patterns
    val currentScreen = Routes.values().firstOrNull { r ->
        currentRoute == r.route ||
                currentRoute.startsWith(r.route + "/") ||
                currentRoute == r.withArg()
    } ?: Routes.Start

    Scaffold(
        topBar = {
            FilmGradesTopBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() },
            ) },
        floatingActionButton = {
            // Add a FAB only on the Start screen
            if (currentScreen == Routes.Start) {
                FloatingActionButton(
                    onClick = { navController.navigate(Routes.EditFilm.createRouteFor(0)) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_film)
                    )
                }
            }
        }
    ){ innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.EditFilm.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = Routes.Start.route) {
                FilmGradesStartScreen(
                    startViewModel = startViewModel,
                    // Navigate to EditTip with the selected tip id using the helper
                    onItemClick = { id -> navController.navigate(Routes.EditFilm.createRouteFor(id)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp)
                )
            }
            composable(
                route = Routes.EditFilm.withArg(),
                arguments = listOf(navArgument(Routes.FILM_ID_ARG) { type = NavType.IntType })
            ) { backStackEntry ->
                val filmId = backStackEntry.arguments?.getInt(Routes.FILM_ID_ARG) ?: 0
                FilmGradesEditScreen(
                    filmGradesViewModel = filmGradesViewModel,
                    onNextButtonClicked = {
                        filmGradesViewModel.saveGradeCalculation()
                        navController.navigate(Routes.GradeResult.route)
                    },
                    backNavigation = { navController.navigateUp() },
                    filmId = filmId,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp)
                )
            }
            composable(route = Routes.GradeResult.route) {
                FilmGradesResultScreen(
                    filmGradesViewModel = filmGradesViewModel,
                    onBackButtonClicked = { navController.navigate(Routes.Start.name) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp)
                )
            }
        }
    }
}