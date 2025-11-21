package com.dayron.filmgrade.ui

import androidx.annotation.StringRes
import com.dayron.filmgrade.R

enum class Routes(@StringRes val title: Int, val route: String) {
    Start(title = R.string.app_name, route = "Start"),
    EditFilm(title = R.string.edit_film, route = "EditFilm"),
    GradeResult(title = R.string.grade_result, route = "GradeResult");

    companion object {
        const val FILM_ID_ARG = "filmId"
    }

    /**
     * The route pattern that accepts a tip id argument, e.g. "EditTip/{tipId}"
     */
    fun withArg(): String = "$route/{$FILM_ID_ARG}"

    /**
     * Build a concrete route for the given id, e.g. "EditTip/3"
     */
    fun createRouteFor(id: Int): String = "$route/$id"
}