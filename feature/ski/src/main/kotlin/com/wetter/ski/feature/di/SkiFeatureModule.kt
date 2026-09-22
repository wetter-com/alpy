package com.wetter.ski.feature.di

import com.wetter.ski.feature.data.SkiAreaRepository
import com.wetter.ski.feature.list.SkiAreaCardMapper
import com.wetter.ski.feature.list.SkiAreaListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin module of the ski feature: repositories, mappers and ViewModels. */
val skiFeatureModule: Module = module {
    single { SkiAreaRepository(get()) }
    factory { SkiAreaCardMapper() }
    viewModelOf(::SkiAreaListViewModel)
}
