package com.wetter.ski.feature.di

import com.wetter.ski.core.host.NetworkStatus
import com.wetter.ski.feature.alpy.area.AreaViewModel
import com.wetter.ski.feature.alpy.area.StayViewModel
import com.wetter.ski.feature.alpy.areas.SkiAreasViewModel
import com.wetter.ski.feature.alpy.data.AlpyAreaRepository
import com.wetter.ski.feature.alpy.data.PlaceRepository
import com.wetter.ski.feature.alpy.home.HomeViewModel
import com.wetter.ski.feature.alpy.map.AlpyMapViewModel
import com.wetter.ski.feature.alpy.onboarding.AlpyOnboardingViewModel
import com.wetter.ski.feature.alpy.profile.ProfileViewModel
import com.wetter.ski.feature.planner.conditions.ConditionsRepository
import com.wetter.ski.feature.planner.data.LivecamRepository
import com.wetter.ski.feature.planner.data.MockPlannerRepository
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.SkiAreaSearchRepository
import com.wetter.ski.feature.planner.offline.MapTileCache
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import java.io.File

/** Koin module of the ski feature: the Alpy screens (design/alpy), their repositories and ViewModels. */
val skiFeatureModule: Module = module {
    // ski areas: mocked list plus the areas picked from the wetter.com search, until the API exists
    single<PlannerRepository> { MockPlannerRepository { get<PlannerStore>().settings.value.pickedSkiAreas.values } }
    single { SkiAreaSearchRepository(get()) }
    single { LivecamRepository(get()) }
    single { ConditionsRepository(get()) }
    single { PlannerStore(androidContext()) }

    // Alpy: ski areas with their day score, places for the brief
    single { AlpyAreaRepository(get(), get()) }
    single { PlaceRepository(get()) }
    viewModelOf(::AlpyMapViewModel)
    viewModel { params -> AreaViewModel(params.get(), get(), get(), get(), get(), get()) }
    viewModel { params -> StayViewModel(params.get(), get(), get()) }
    viewModelOf(::AlpyOnboardingViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SkiAreasViewModel)
    viewModelOf(::ProfileViewModel)

    // the 3D map's tiles, fonts and livecam photos (not in the cache folder, which the system clears)
    single {
        MapTileCache(
            File(androidContext().noBackupFilesDir, "http/map"),
            getOrNull<NetworkStatus>() ?: NetworkStatus.AlwaysOnline,
        )
    }
}
