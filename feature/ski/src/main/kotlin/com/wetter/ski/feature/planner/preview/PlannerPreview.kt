package com.wetter.ski.feature.planner.preview

import android.app.Activity
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.content.res.Configuration.UI_MODE_TYPE_NORMAL
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.LegalLinks
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.host.SkiPageTrack
import com.wetter.ski.core.host.SubscriptionProvider
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.MockPlannerRepository
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.SkillLevel
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerTheme
import com.wetter.ski.feature.planner.notify.BriefScheduler
import com.wetter.ski.feature.planner.offline.OfflineSync
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.compose.KoinApplicationPreview
import org.koin.dsl.module
import java.time.LocalDate

/** Light and dark previews in German, as in the wetter.com app (detekt knows this annotation). */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Light", locale = "de")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL, locale = "de")
annotation class PreviewLightDarkGermanLocale

/**
 * Wraps a preview in the planner theme on the page colour, with a preview Koin context for the composables that
 * inject host services (consent, subscription, legal links, analytics).
 */
@Composable
fun PlannerPreview(content: @Composable () -> Unit) {
    KoinApplicationPreview(application = { modules(PreviewHostModule) }) {
        PlannerTheme {
            Box(Modifier.background(PlannerColors.page)) { content() }
        }
    }
}

/** A planner with a trip to Hochzillertal tomorrow for a mixed group of four, as most previews need one. */
val PreviewSettings = PlannerSettings(
    onboardingDone = true,
    trip = Trip("hochzillertal", LocalDate.now().plusDays(1), days = 2),
    group = Group(size = 4, skills = setOf(SkillLevel.BEGINNER, SkillLevel.INTERMEDIATE, SkillLevel.ADVANCED)),
    favourites = setOf("hochzillertal", "hintertux"),
)

/** The planner ViewModel with the mock data and [settings], nothing stored and no notifications scheduled. */
@Composable
fun rememberPreviewViewModel(settings: PlannerSettings = PreviewSettings): PlannerViewModel {
    val context = LocalContext.current
    return remember(settings) {
        PlannerViewModel(
            repository = MockPlannerRepository(),
            store = PlannerStore(context, initial = settings),
            scheduler = BriefScheduler(context),
            analytics = PreviewAnalytics,
            offlineSync = OfflineSync(context),
        )
    }
}

/** Consent decided with everything allowed: previews show the full screens. */
class PreviewConsentProvider(state: ConsentState = PreviewConsentState) : ConsentProvider {
    override val state: StateFlow<ConsentState> = MutableStateFlow(state)
    override val hasSettingsScreen = true
    override fun acceptAll() = Unit
    override fun denyAll() = Unit
    override fun retry() = Unit
    override fun save(granted: Set<ConsentPurpose>) = Unit
    override suspend fun openSettings(activity: Activity) = Unit
}

val PreviewConsentState = ConsentState(ConsentState.Status.DECIDED, ConsentPurpose.entries.toSet(), partners = 42)

private object PreviewSubscription : SubscriptionProvider {
    override val isPremium: StateFlow<Boolean> = MutableStateFlow(false)
    override val monthlyPrice: StateFlow<String?> = MutableStateFlow("3,99 €")
    override val canPurchase = true
    override suspend fun purchase(activity: Activity) = false
    override fun manage(activity: Activity) = Unit
}

private object PreviewAnalytics : SkiAnalytics {
    override fun trackPage(track: SkiPageTrack) = Unit
    override fun trackOverlay(overlayType: String, open: Boolean) = Unit
}

private val PreviewHostModule = module {
    single<ConsentProvider> { PreviewConsentProvider() }
    single<SubscriptionProvider> { PreviewSubscription }
    single<SkiAnalytics> { PreviewAnalytics }
    single { LegalLinks(privacyPolicyUrl = "https://example.com/privacy", imprintUrl = "https://example.com/imprint") }
}
