package com.wetter.ski.feature.di

import com.wetter.ski.feature.data.SkiAreaRepository
import com.wetter.ski.feature.list.SkiAreaCardMapper
import com.wetter.ski.feature.list.SkiAreaListViewModel
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.data.LivecamRepository
import com.wetter.ski.feature.planner.data.MockPlannerRepository
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.SkiAreaSearchRepository
import com.wetter.ski.feature.planner.notify.BriefScheduler
import com.wetter.ski.feature.planner.search.SkiAreaSearchViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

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
    viewModelOf(::SkiAreaSearchViewModel)
    single { PlannerStore(androidContext()) }
    single { BriefScheduler(androidContext()) }
    viewModelOf(::PlannerViewModel)
}
