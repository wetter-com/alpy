package com.wetter.ski.feature.ui

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.SkiHostConfigProvider
import org.koin.compose.koinInject

/**
 * Applies the host's locale (`SkiHostConfig.locale`) to everything below, so `stringResource`
 * resolves the right `values-xx` folder regardless of the device language. This mirrors the web
 * app, where the locale came from the host via `?locale=` / `Accept-Language`.
 *
 * Popups and bottom sheets open their own window whose root re-provides the platform locals, so
 * their content must be wrapped in [SkiLocalized] again.
 */
@Composable
fun SkiLocalized(content: @Composable () -> Unit) {
    val provider: SkiHostConfigProvider = koinInject()
    val config by provider.config.collectAsStateWithLifecycle()
    val base = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val localized = remember(base, baseConfiguration, config.locale) {
        val configuration = Configuration(baseConfiguration).apply { setLocale(config.locale) }
        base.createConfigurationContext(configuration)
    }
    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides localized.resources.configuration,
        LocalResources provides localized.resources,
        content = content,
    )
}
