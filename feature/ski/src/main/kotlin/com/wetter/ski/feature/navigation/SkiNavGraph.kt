package com.wetter.ski.feature.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.wetter.ski.feature.list.SkiAreaListScreen
import com.wetter.ski.feature.ui.SkiLocalized

/** Adds the four ski screens to a host NavGraph. Remaining screens are placeholders until their work package lands. */
fun NavGraphBuilder.skiNavGraph(navController: NavController) {
    composable<SkiRoute.SkiAreaList> {
        SkiLocalized {
            SkiAreaListScreen(
                onOpenSkiArea = { id, _ -> navController.navigate(SkiRoute.SkiAreaDetail(id)) },
            )
        }
    }
    composable<SkiRoute.SkiAreaDetail> { entry ->
        val route = entry.toRoute<SkiRoute.SkiAreaDetail>()
        SkiLocalized { PlaceholderScreen("Ski area ${route.id} – overview") }
    }
    composable<SkiRoute.SkiAreaWeather> { entry ->
        val route = entry.toRoute<SkiRoute.SkiAreaWeather>()
        SkiLocalized { PlaceholderScreen("Ski area ${route.id} – weather & snow (${route.elevation})") }
    }
    composable<SkiRoute.SkiAreaSlopes> { entry ->
        val route = entry.toRoute<SkiRoute.SkiAreaSlopes>()
        SkiLocalized { PlaceholderScreen("Ski area ${route.id} – slopes & lifts") }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title)
    }
}
