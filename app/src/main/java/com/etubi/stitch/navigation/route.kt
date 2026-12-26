package com.etubi.stitch.navigation

import androidx.navigation3.runtime.NavKey
import com.etubi.stitch.itchParser.ItchGame
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route: NavKey {

    @Serializable
    data object GameFeed: Route,  NavKey

    @Serializable
    data class GamePage(val game: ItchGame): Route, NavKey

    @Serializable
    data object Library : Route
    @Serializable
    data object Settings : Route
}