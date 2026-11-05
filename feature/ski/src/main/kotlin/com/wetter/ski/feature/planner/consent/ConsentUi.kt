@file:Suppress("TooManyFunctions")

package com.wetter.ski.feature.planner.consent

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.ConsentDisplayReason
import com.wetter.ski.core.host.ConsentFirstLayerEvent
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.LegalLinks
import com.wetter.ski.core.host.SubscriptionProvider
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.GondolaLoader
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.plannerSwitchColors
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewConsentProvider
import com.wetter.ski.feature.planner.preview.PreviewConsentState
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/** How each purpose is explained to the user: who gets which data, for what. */
private data class PurposeText(val icon: ImageVector, @param:StringRes val title: Int, @param:StringRes val text: Int)

private val PurposeTexts = mapOf(
    ConsentPurpose.MAP_SERVICES to PurposeText(
        Icons.Outlined.Map,
        R.string.ski_planner_consent_purpose_map_title,
        R.string.ski_planner_consent_purpose_map_text,
    ),
    ConsentPurpose.ANALYTICS to PurposeText(
        Icons.Outlined.Insights,
        R.string.ski_planner_consent_purpose_analytics_title,
        R.string.ski_planner_consent_purpose_analytics_text,
    ),
    ConsentPurpose.CRASH_REPORTS to PurposeText(
        Icons.Outlined.BugReport,
        R.string.ski_planner_consent_purpose_crash_title,
        R.string.ski_planner_consent_purpose_crash_text,
    ),
    ConsentPurpose.GAME_LEADERBOARD to PurposeText(
        Icons.Outlined.EmojiEvents,
        R.string.ski_planner_consent_purpose_game_title,
        R.string.ski_planner_consent_purpose_game_text,
    ),
    ConsentPurpose.MESSAGING to PurposeText(
        Icons.Outlined.NotificationsActive,
        R.string.ski_planner_consent_purpose_messaging_title,
        R.string.ski_planner_consent_purpose_messaging_text,
    ),
)

/**
 * First layer, pay or okay as in the wetter.com app (`PURSpiegelScreen`): use Snowthority free by accepting,
 * or subscribe to Premium without tracking. Declining is only possible in the Privacy Center, and then the
 * screen comes back (see `SkiConsentManager`). Shown after the set-up and whenever consent is due again.
 */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@Composable
fun ConsentScreen(state: ConsentState, consent: ConsentProvider) {
    val subscription: SubscriptionProvider = koinInject()
    val legal: LegalLinks = koinInject()
    val price by subscription.monthlyPrice.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var purchasing by remember { mutableStateOf(false) }
    var accepting by remember { mutableStateOf(false) }

    // no way around the choice: back leaves the app, as closing it would (and the screen comes back next time)
    BackHandler { activity?.moveTaskToBack(true) }
    // tracked as shown, and remembered as unanswered until a choice is made (wetter.com setConsentDisplayed)
    LifecycleEventEffect(
        Lifecycle.Event.ON_RESUME
    ) { if (state.status == ConsentState.Status.REQUIRED) consent.onScreenShown() }

    val processing = stringResource(R.string.ski_planner_consent_processing)
    val premiumText = listOfNotNull(
        stringResource(R.string.ski_planner_consent_premium_text),
        price?.let { stringResource(R.string.ski_planner_consent_paid_price, it) }
            ?: stringResource(R.string.ski_planner_consent_paid),
        if (subscription.isDemo) stringResource(R.string.ski_planner_consent_demo_no_payment) else null,
    ).joinToString(" ")

    PrivacySettingsLauncher(consent) { openPrivacyCenter, openingPrivacyCenter ->
        val busy = purchasing || accepting || openingPrivacyCenter
        Box(Modifier.fillMaxSize()) {
            PhotoHeaderScreen(photo = R.drawable.ski_planner_bg_resorts) {
                Eyebrow(stringResource(R.string.ski_planner_consent_eyebrow_privacy))
                Text(
                    stringResource(R.string.ski_planner_consent_welcome),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    stringResource(R.string.ski_planner_consent_choose),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PlannerColors.inkMuted,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )
                when (state.status) {
                    ConsentState.Status.UNAVAILABLE -> {
                        RiskNote(stringResource(R.string.ski_planner_consent_unavailable))
                        Spacer(Modifier.height(12.dp))
                        PrimaryButton(stringResource(R.string.ski_planner_consent_try_again), consent::retry)
                    }
                    ConsentState.Status.LOADING -> Box(
                        Modifier.fillMaxWidth().height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GondolaLoader()
                    }
                    ConsentState.Status.PREMIUM_OPT_IN, ConsentState.Status.DECIDED -> Unit
                    else -> {
                        ChoiceCard(
                            title = stringResource(R.string.ski_planner_consent_free_title),
                            text = stringResource(R.string.ski_planner_consent_free_text),
                            button = if (accepting) {
                                processing
                            } else {
                                stringResource(R.string.ski_planner_consent_accept_continue)
                            },
                            shimmer = true,
                            enabled = !busy,
                            onClick = {
                                accepting = true
                                consent.track(ConsentFirstLayerEvent.ACCEPT_ALL)
                                consent.acceptAll()
                                accepting = false
                            },
                        )
                        Spacer(Modifier.height(12.dp))
                        ChoiceCard(
                            title = stringResource(R.string.ski_planner_consent_premium_title),
                            text = premiumText,
                            button = when {
                                purchasing -> processing
                                subscription.canPurchase -> stringResource(R.string.ski_planner_consent_subscribe)
                                else -> stringResource(R.string.ski_planner_consent_premium_unavailable)
                            },
                            enabled = subscription.canPurchase && !busy && activity != null,
                            onClick = {
                                purchasing = true
                                scope.launch {
                                    activity?.let { subscription.purchase(it) }
                                    purchasing = false
                                }
                            },
                        )
                        Spacer(Modifier.height(16.dp))
                        SecondaryButton(
                            stringResource(R.string.ski_planner_consent_privacy_center),
                            { if (!busy) openPrivacyCenter() },
                            leading = Icons.Outlined.Shield
                        )
                        Spacer(Modifier.height(20.dp))
                        // wetter.com order: the two choices, the Privacy Center, then the partner details with links
                        // into it
                        PartnersCard(state.partners, onOpenDetails = { if (!busy) openPrivacyCenter() })
                        LegalLinksRow(legal, onPrivacy = {
                            consent.track(ConsentFirstLayerEvent.PRIVACY_POLICY_LINK)
                            uriHandler.openUri(legal.privacyPolicyUrl)
                        }, onImprint = {
                            consent.track(ConsentFirstLayerEvent.IMPRINT_LINK)
                            uriHandler.openUri(legal.imprintUrl)
                        })
                    }
                }
            }
            // wetter.com: a translucent "Processing…" layer while a choice is saved or the Privacy Center opens
            if (busy) ProcessingOverlay()
        }
    }
}

@Composable
private fun ProcessingOverlay() {
    Box(
        Modifier.fillMaxSize().background(
            PlannerColors.page.copy(alpha = 0.95f)
        ).clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            GondolaLoader()
            Text(
                stringResource(R.string.ski_planner_consent_processing),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

/** Plain loading page while the consent platform starts (wetter.com shows its loader screen). */
@Composable
fun ConsentLoading() {
    Box(Modifier.fillMaxSize().background(PlannerColors.page), contentAlignment = Alignment.Center) {
        GondolaLoader()
    }
}

/**
 * After buying Premium everything is declined (wetter.com `finalizePurchase`); this screen asks once whether
 * pseudonymous usage statistics may stay on (`ShopPremiumOptInScreen`).
 */
@Composable
fun PremiumOptInScreen(consent: ConsentProvider) {
    val activity = LocalActivity.current
    var analytics by remember { mutableStateOf(false) }
    BackHandler { activity?.moveTaskToBack(true) }
    PhotoHeaderScreen(photo = R.drawable.ski_planner_bg_morning) {
        Eyebrow(stringResource(R.string.ski_planner_consent_premium_eyebrow))
        Text(
            stringResource(R.string.ski_planner_consent_you_are_premium),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            stringResource(R.string.ski_planner_consent_premium_text),
            style = MaterialTheme.typography.bodyLarge,
            color = PlannerColors.inkMuted,
            modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
        )
        PlannerCard(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().toggleable(analytics, role = Role.Switch) { analytics = it },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.ski_planner_consent_premium_analytics),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                )
                Switch(analytics, null, colors = plannerSwitchColors())
            }
        }
        Text(
            stringResource(R.string.ski_planner_consent_premium_map_note),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 12.dp, bottom = 18.dp)
        )
        PrimaryButton(
            stringResource(R.string.ski_planner_consent_continue),
            { consent.completePremiumOptIn(analytics) }
        )
    }
}

/** One side of pay or okay: title, what it means, and its button. */
@Suppress("LongParameterList") // the card's texts and button state, all used together
@Composable
private fun ChoiceCard(
    title: String,
    text: String,
    button: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shimmer: Boolean = false,
) {
    PlannerCard(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = PlannerColors.inkMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
        )
        if (enabled) {
            PrimaryButton(button, onClick, shimmer = shimmer)
        } else {
            Box(
                Modifier.fillMaxWidth().height(
                    56.dp
                ).clip(RoundedCornerShape(28.dp)).background(PlannerColors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(button, style = MaterialTheme.typography.labelLarge, color = PlannerColors.inkMuted)
            }
        }
    }
}

/** wetter.com `pur_onboarding_partners_detail_text`: who processes what, with the partner count from the CMP. */
@Composable
private fun PartnersCard(partners: Int?, onOpenDetails: () -> Unit) {
    // "N partners" and "purposes" open the Privacy Center, as the links in wetter.com's ConsentDescription
    val link = TextLinkStyles(
        SpanStyle(
            color = PlannerColors.ink,
            fontWeight = FontWeight.SemiBold,
            textDecoration = TextDecoration.Underline
        )
    )
    fun AnnotatedString.Builder.detailsLink(text: String) =
        withLink(LinkAnnotation.Clickable(text, link) { onOpenDetails() }) { append(text) }
    val links = mapOf(
        PARTNERS_MARK to pluralStringResource(
            R.plurals.ski_planner_consent_partners,
            partners ?: 0,
            partners?.toString() ?: "–"
        ),
        PURPOSES_MARK to stringResource(R.string.ski_planner_consent_purposes_link),
    )
    val text = stringResource(R.string.ski_planner_consent_partners_text, PARTNERS_MARK, PURPOSES_MARK)
    val details = stringResource(R.string.ski_planner_consent_details_description)
    PlannerCard(Modifier.fillMaxWidth(), warm = false) {
        Text(
            buildAnnotatedString {
                var from = 0
                while (from < text.length) {
                    val next = links.keys.map { it to text.indexOf(it, from) }.filter { it.second >= 0 }
                        .minByOrNull { it.second }
                    if (next == null) {
                        append(text.substring(from))
                        break
                    }
                    append(text.substring(from, next.second))
                    detailsLink(links.getValue(next.first))
                    from = next.second + next.first.length
                }
            },
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.semantics { contentDescription = details },
        )
        Spacer(Modifier.height(4.dp))
        ConsentPurpose.entries.forEach { PurposeRow(it) }
        Text(
            stringResource(R.string.ski_planner_consent_change_anytime),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun LegalLinksRow(legal: LegalLinks, onPrivacy: () -> Unit, onImprint: () -> Unit) {
    if (legal.privacyPolicyUrl.isBlank() && legal.imprintUrl.isBlank()) return
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center) {
        if (legal.privacyPolicyUrl.isNotBlank()) {
            TextButton(onClick = onPrivacy) {
                Text(stringResource(R.string.ski_planner_consent_privacy_policy), color = PlannerColors.ink)
            }
        }
        if (legal.imprintUrl.isNotBlank()) {
            TextButton(onClick = onImprint) {
                Text(stringResource(R.string.ski_planner_consent_imprint), color = PlannerColors.ink)
            }
        }
    }
}

@Composable
private fun PurposeRow(p: ConsentPurpose, trailing: (@Composable () -> Unit)? = null) {
    val t = PurposeTexts.getValue(p)
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(PlannerColors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(t.icon, null, tint = PlannerColors.ink, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(t.title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(t.text),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        trailing?.let {
            Spacer(Modifier.width(8.dp))
            it()
        }
    }
}

/**
 * Gives [content] an "open privacy settings" action: the CMP's own second layer (Usercentrics) when there is
 * one, otherwise the app's toggles in a sheet.
 */
@Composable
fun PrivacySettingsLauncher(
    consent: ConsentProvider,
    content: @Composable (open: () -> Unit, opening: Boolean) -> Unit
) {
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    var sheet by remember { mutableStateOf(false) }
    var opening by remember { mutableStateOf(false) }
    content({
        if (consent.hasSettingsScreen && activity != null) {
            opening = true
            scope.launch { try { consent.openSettings(activity) } finally { opening = false } }
        } else {
            sheet = true
        }
    }, opening)
    if (sheet) ConsentSettingsSheet(consent) { sheet = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConsentSettingsSheet(consent: ConsentProvider, onDismiss: () -> Unit) {
    var granted by remember { mutableStateOf(consent.state.value.granted) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PlannerColors.surface) {
        ConsentSettingsContent(
            consent = consent,
            granted = granted,
            onGrantedChange = { granted = it },
            onDismiss = onDismiss,
        )
    }
}

/** The app's own privacy settings: a switch per purpose and the three choices of the CMP's second layer. */
@Composable
private fun ConsentSettingsContent(
    consent: ConsentProvider,
    granted: Set<ConsentPurpose>,
    onGrantedChange: (Set<ConsentPurpose>) -> Unit,
    onDismiss: () -> Unit,
) {
    Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Text(
            stringResource(R.string.ski_planner_consent_privacy_center),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            stringResource(R.string.ski_planner_consent_sheet_hint),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
        )
        ConsentPurpose.entries.forEach { p ->
            val on = p in granted
            Box(
                Modifier.toggleable(on, role = Role.Switch) {
                    onGrantedChange(if (it) granted + p else granted - p)
                }
            ) {
                PurposeRow(p) {
                    Switch(on, null, colors = plannerSwitchColors())
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        // the same three choices as the Usercentrics second layer
        PrimaryButton(stringResource(R.string.ski_planner_consent_accept_all), {
            consent.acceptAll()
            onDismiss()
        })
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton(stringResource(R.string.ski_planner_consent_deny_all), {
                consent.denyAll()
                onDismiss()
            }, Modifier.weight(1f))
            SecondaryButton(stringResource(R.string.ski_planner_consent_save_choices), {
                consent.save(granted)
                onDismiss()
            }, Modifier.weight(1f))
        }
    }
}

/** Profile → Privacy: what is allowed now, the way back into the settings, and the Premium subscription. */
@Composable
fun PrivacyCard(state: ConsentState, consent: ConsentProvider) {
    val subscription: SubscriptionProvider = koinInject()
    val premium by subscription.isPremium.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    PrivacySettingsLauncher(consent) { open, _ ->
        PlannerCard(Modifier.fillMaxWidth()) {
            ConsentPurpose.entries.forEachIndexed { i, p ->
                if (i > 0) HorizontalDivider(color = PlannerColors.outline)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(PurposeTexts.getValue(p).title),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    val allowed = state.allows(p)
                    Text(
                        stringResource(
                            if (allowed) R.string.ski_planner_consent_allowed else R.string.ski_planner_consent_off
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (allowed) PlannerColors.ink else PlannerColors.inkMuted
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                stringResource(R.string.ski_planner_consent_privacy_settings),
                open,
                leading = Icons.Outlined.Shield
            )
            if (premium) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(
                        if (subscription.isDemo) {
                            R.string.ski_planner_consent_premium_status_demo
                        } else {
                            R.string.ski_planner_consent_premium_status
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
                TextButton(onClick = { activity?.let(subscription::manage) }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(
                            if (subscription.isDemo) {
                                R.string.ski_planner_consent_end_demo
                            } else {
                                R.string.ski_planner_consent_manage_subscription
                            }
                        ),
                        color = PlannerColors.ink
                    )
                }
            }
        }
    }
}

/** Shown instead of the 3D map until the map services are allowed. */
@Composable
fun MapConsentPlaceholder(state: ConsentState, consent: ConsentProvider) {
    PrivacySettingsLauncher(consent) { open, _ ->
        PhotoHeaderScreen(photo = R.drawable.ski_planner_bg_detail) {
            Eyebrow(stringResource(R.string.ski_planner_consent_map_eyebrow))
            Text(
                stringResource(R.string.ski_planner_consent_map_question),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(16.dp))
            PlannerCard(Modifier.fillMaxWidth()) { PurposeRow(ConsentPurpose.MAP_SERVICES) }
            Spacer(Modifier.height(18.dp))
            if (state.status == ConsentState.Status.DECIDED) {
                PrimaryButton(
                    stringResource(R.string.ski_planner_consent_allow_map),
                    { consent.save(state.granted + ConsentPurpose.MAP_SERVICES) },
                    leading = Icons.Outlined.Map
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    stringResource(R.string.ski_planner_consent_privacy_settings),
                    open,
                    leading = Icons.Outlined.Shield
                )
            } else {
                Text(
                    stringResource(R.string.ski_planner_consent_choose_first),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

/** Stand-ins for the two links in the partner text, replaced by the clickable link texts. */
private const val PARTNERS_MARK = "\u0001"
private const val PURPOSES_MARK = "\u0002"

/** The first layer as shown to a free user, while the CMP starts, and when it could not load. */
private class ConsentScreenStateProvider : PreviewParameterProvider<ConsentState> {
    override val values = sequenceOf(
        ConsentState(ConsentState.Status.REQUIRED, partners = 42, reason = ConsentDisplayReason.PUR_REQUIRED),
        ConsentState.Loading,
        ConsentState(ConsentState.Status.UNAVAILABLE),
    )
}

@PreviewLightDarkGermanLocale
@Composable
private fun ConsentScreenPreview(@PreviewParameter(ConsentScreenStateProvider::class) state: ConsentState) {
    PlannerPreview { ConsentScreen(state, PreviewConsentProvider(state)) }
}

@PreviewLightDarkGermanLocale
@Composable
private fun PremiumOptInScreenPreview() {
    PlannerPreview {
        PremiumOptInScreen(PreviewConsentProvider(ConsentState(ConsentState.Status.PREMIUM_OPT_IN)))
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun ConsentLoadingPreview() {
    PlannerPreview { ConsentLoading() }
}

@PreviewLightDarkGermanLocale
@Composable
private fun MapConsentPlaceholderPreview() {
    val state = PreviewConsentState.copy(granted = PreviewConsentState.granted - ConsentPurpose.MAP_SERVICES)
    PlannerPreview { MapConsentPlaceholder(state, PreviewConsentProvider(state)) }
}

@PreviewLightDark
@Composable
private fun PrivacyCardPreview() {
    val state = PreviewConsentState.copy(granted = setOf(ConsentPurpose.CRASH_REPORTS))
    PlannerPreview {
        Column(Modifier.padding(16.dp)) { PrivacyCard(state, PreviewConsentProvider(state)) }
    }
}

@PreviewLightDark
@Composable
private fun ConsentSettingsContentPreview() {
    PlannerPreview {
        Box(Modifier.background(PlannerColors.surface).padding(top = 16.dp)) {
            ConsentSettingsContent(
                consent = PreviewConsentProvider(),
                granted = setOf(ConsentPurpose.MAP_SERVICES, ConsentPurpose.CRASH_REPORTS),
                onGrantedChange = {},
                onDismiss = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ConsentChoicesPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ChoiceCard(
                title = stringResource(R.string.ski_planner_consent_free_title),
                text = stringResource(R.string.ski_planner_consent_free_text),
                button = stringResource(R.string.ski_planner_consent_accept_continue),
                onClick = {},
                shimmer = true,
            )
            ChoiceCard(
                title = stringResource(R.string.ski_planner_consent_premium_title),
                text = stringResource(R.string.ski_planner_consent_premium_text),
                button = stringResource(R.string.ski_planner_consent_processing),
                onClick = {},
                enabled = false,
            )
            Box(Modifier.fillMaxWidth().height(160.dp)) { ProcessingOverlay() }
        }
    }
}
