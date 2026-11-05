package com.wetter.ski.feature.di

import com.wetter.ski.core.host.NetworkStatus
import com.wetter.ski.feature.alpy.area.AreaViewModel
import com.wetter.ski.feature.alpy.area.StayViewModel
import com.wetter.ski.feature.alpy.data.AlpyAreaRepository
import com.wetter.ski.feature.alpy.data.PlaceRepository
import com.wetter.ski.feature.alpy.map.AlpyMapViewModel
import com.wetter.ski.feature.alpy.onboarding.AlpyOnboardingViewModel
import com.wetter.ski.feature.data.SkiAreaRepository
import com.wetter.ski.feature.list.SkiAreaCardMapper
import com.wetter.ski.feature.list.SkiAreaListViewModel
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.conditions.ConditionsRepository
import com.wetter.ski.feature.planner.conditions.ConditionsViewModel
import com.wetter.ski.feature.planner.data.LivecamRepository
import com.wetter.ski.feature.planner.data.MockPlannerRepository
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.SkiAreaSearchRepository
import com.wetter.ski.feature.planner.notify.BriefScheduler
import com.wetter.ski.feature.planner.offline.MapTileCache
import com.wetter.ski.feature.planner.offline.OfflineSync
import com.wetter.ski.feature.planner.search.SkiAreaSearchViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import java.io.File

/** Koin module of the ski feature: repositories, mappers and ViewModels. */
val skiFeatureModule: Module = module {
    // wetter.com web-app port (kept for the main-app integration)
    single { SkiAreaRepository(get()) }
    factory { SkiAreaCardMapper() }
    viewModelOf(::SkiAreaListViewModel)

    // ski planner (alpy design), mocked data until the API exists
    single<PlannerRepository> { MockPlannerRepository { get<PlannerStore>().settings.value.pickedSkiAreas.values } }
    single { SkiAreaSearchRepository(get()) }
    single { LivecamRepository(get()) }
    single { ConditionsRepository(get()) }
    viewModelOf(::ConditionsViewModel)

    // Alpy (design/alpy): ski areas with their day score, the score map
    single { AlpyAreaRepository(get(), get()) }
    viewModelOf(::AlpyMapViewModel)
    single { PlaceRepository(get()) }
    viewModel { params -> AreaViewModel(params.get(), get(), get(), get(), get(), get()) }
    viewModel { params -> StayViewModel(params.get(), get(), get()) }
    viewModelOf(::AlpyOnboardingViewModel)
    viewModelOf(::SkiAreaSearchViewModel)
    single { PlannerStore(androidContext()) }
    single { BriefScheduler(androidContext()) }
    // offline: the saved places' data and map terrain on the device (not in the cache folder, which the system clears)
    single { OfflineSync(androidContext()) }
    single {
        MapTileCache(
            File(androidContext().noBackupFilesDir, "http/map"),
            getOrNull<NetworkStatus>() ?: NetworkStatus.AlwaysOnline,
        )
    }
    viewModelOf(::PlannerViewModel)
}
