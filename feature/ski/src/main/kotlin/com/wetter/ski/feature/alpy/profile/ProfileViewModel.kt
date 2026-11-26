package com.wetter.ski.feature.alpy.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.alpy.data.AlpyAreaRepository
import com.wetter.ski.feature.alpy.data.AlpyNotification
import com.wetter.ski.feature.alpy.data.GameMood
import com.wetter.ski.feature.alpy.data.GameProgress
import com.wetter.ski.feature.alpy.data.GameStreak
import com.wetter.ski.feature.alpy.data.Place
import com.wetter.ski.feature.alpy.data.StayPlace
import com.wetter.ski.feature.alpy.data.TimeLeft
import com.wetter.ski.feature.alpy.data.WeekDayState
import com.wetter.ski.feature.alpy.data.toStay
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.data.PlannerSettings
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * The Profile and Settings (part-7): the Snow Rush streak as it stands today, the pushes, the stay and the privacy
 * choice. [measuring]: whether measuring app use is allowed; null until the user decided.
 */
data class ProfileUiState(
    val today: LocalDate = LocalDate.now(),
    val game: GameProgress = GameProgress(),
    val mood: GameMood = GameMood.FIRST_VISIT,
    val week: List<WeekDayState> = emptyList(),
    val timeLeft: TimeLeft? = null,
    val stay: StayPlace? = null,
    val notificationsOff: Set<String> = emptySet(),
    val measuring: Boolean? = null,
) {
    fun isOn(notification: AlpyNotification) = notification.name !in notificationsOff
}

class ProfileViewModel(
    private val store: PlannerStore,
    private val consent: ConsentProvider,
    private val repository: AlpyAreaRepository,
    private val analytics: SkiAnalytics,
) : ViewModel() {
    private val state = MutableStateFlow(ProfileUiState().with(store.settings.value, consent.state.value))
    val ui: StateFlow<ProfileUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(store.settings, consent.state) { s, c -> s to c }.collect { (s, c) ->
                state.update { it.with(s, c) }
            }
        }
    }

    /** The clock moved on (the screen came back): the streak is settled for today, the time left counts down. */
    fun refresh() = state.update { it.with(store.settings.value, consent.state.value) }

    fun setNotification(notification: AlpyNotification, on: Boolean) {
        analytics.trackEvent(PlannerEvents.notificationChanged(notification.name.lowercase(), on))
        store.setNotification(notification, on)
    }

    /** The place switcher from Settings; the brief, when on, follows the new stay. */
    fun setStay(place: Place) {
        analytics.trackEvent(PlannerEvents.stayChanged())
        store.update { s -> s.copy(alpyStay = place.toStay(), alpyBriefStay = s.alpyBriefStay?.let { place.name }) }
    }

    /** The area the place switcher looks around: where the brief was started, else a favourite, else any area. */
    fun stayArea(): Resort? {
        val s = store.settings.value
        return (listOfNotNull(s.alpyBriefAreaId) + s.favourites).firstNotNullOfOrNull(repository::area)
            ?: repository.areas().firstOrNull()
    }

    /** The privacy sheet from Settings: the same choice as in the onboarding. */
    fun acceptPrivacy() {
        analytics.trackEvent(PlannerEvents.privacyChoice(accepted = true))
        consent.acceptAll()
    }

    fun denyPrivacy() {
        analytics.trackEvent(PlannerEvents.privacyChoice(accepted = false))
        consent.denyAll()
    }

    private fun ProfileUiState.with(s: PlannerSettings, c: ConsentState): ProfileUiState {
        val now = LocalDateTime.now()
        val game = GameStreak.settle(s.game, now.toLocalDate())
        return copy(
            today = now.toLocalDate(),
            game = game,
            mood = GameStreak.mood(game, now.toLocalDate()),
            week = GameStreak.week(game, now.toLocalDate()),
            timeLeft = GameStreak.timeLeft(game, now),
            stay = s.alpyStay,
            notificationsOff = s.notificationsOff,
            measuring = (ConsentPurpose.ANALYTICS in c.granted).takeIf { c.status == ConsentState.Status.DECIDED },
        )
    }
}
