package com.wetter.ski.feature.alpy.area

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.components.DesignComesLater

@Composable
fun AreaPageScreen(areaId: String, actions: AreaActions) =
    AreaScaffold(areaId, null, actions) { DesignComesLater(areaId, Modifier.fillMaxSize()) }

@Composable
fun AreaWeatherScreen(areaId: String, actions: AreaActions) =
    AreaScaffold(areaId, AreaTab.WEATHER, actions) { DesignComesLater(areaId, Modifier.fillMaxSize()) }

@Composable
fun AreaLiftsScreen(areaId: String, actions: AreaActions) =
    AreaScaffold(areaId, AreaTab.LIFTS, actions) { DesignComesLater(areaId, Modifier.fillMaxSize()) }

@Composable
fun AreaPistesScreen(areaId: String, actions: AreaActions) =
    AreaScaffold(areaId, AreaTab.PISTES, actions) { DesignComesLater(areaId, Modifier.fillMaxSize()) }
