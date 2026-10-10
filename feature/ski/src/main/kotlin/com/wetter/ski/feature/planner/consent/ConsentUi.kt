package com.wetter.ski.feature.planner.consent

import com.wetter.ski.feature.planner.designsystem.plannerSwitchColors
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.ConsentFirstLayerEvent
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.LegalLinks
import com.wetter.ski.core.host.SubscriptionProvider
import org.koin.compose.koinInject
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import kotlinx.coroutines.launch

/** How each purpose is explained to the user: who gets which data, for what. */
private data class PurposeText(val icon: ImageVector, val title: String, val text: String)

private val PurposeTexts = mapOf(
    ConsentPurpose.MAP_SERVICES to PurposeText(
        Icons.Outlined.Map, "3D map services",
        "Satellite images from Esri, terrain from Amazon Web Services and map fonts from MapLibre. These companies receive your IP address when the map loads.",
    ),
    ConsentPurpose.ANALYTICS to PurposeText(
        Icons.Outlined.Insights, "Usage statistics",
        "Which screens are opened, without your name or location. It helps us decide what to improve.",
    ),
)

/**
 * First layer, pay or okay as in the wetter.com app (`PURSpiegelScreen`): use Snowthority free by accepting,
 * or subscribe to Premium without tracking. Declining is only possible in the Privacy Center, and then the
 * screen comes back (see `SkiConsentManager`). Shown after the set-up and whenever consent is due again.
 */
@Composable
fun ConsentScreen(state: ConsentState, consent: ConsentProvider) {
    val subscription: SubscriptionProvider = koinInject()
    val legal: LegalLinks = koinInject()
    val price by subscription.monthlyPrice.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    var purchasing by remember { mutableStateOf(false) }

    BackHandler { /* a choice is needed first, as in the wetter.com app */ }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { if (state.status == ConsentState.Status.REQUIRED) consent.track(ConsentFirstLayerEvent.SHOWN) }

    PrivacySettingsLauncher(consent) { openPrivacyCenter ->
        PhotoHeaderScreen(photo = R.drawable.planner_bg_resorts) {
            Eyebrow("Privacy")
            Text("Welcome!", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 4.dp))
            Text("Choose how you want to use Snowthority.", style = MaterialTheme.typography.bodyLarge, color = PlannerColors.inkMuted,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
            when (state.status) {
                ConsentState.Status.UNAVAILABLE -> {
                    RiskNote("Couldn't load the privacy settings: check your connection and try again.")
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton("Try again", consent::retry)
                }
                ConsentState.Status.LOADING -> Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PlannerColors.ink, modifier = Modifier.size(32.dp))
                }
                else -> {
                    ChoiceCard(
                        title = "Free, with tracking",
                        text = "Storage and processing of your data for the 3D map and usage statistics, together with third-party providers.",
                        button = "Accept & continue",
                        onClick = { consent.track(ConsentFirstLayerEvent.ACCEPT_ALL); consent.acceptAll() },
                    )
                    Spacer(Modifier.height(12.dp))
                    ChoiceCard(
                        title = "Premium, without tracking",
                        text = "No usage statistics and no data for third-party providers unless you switch them on. Paid subscription" +
                            (price?.let { ", $it / month." } ?: ".") +
                            (if (subscription.isDemo) " Demo build: no payment is taken." else ""),
                        button = when {
                            purchasing -> "Processing …"
                            subscription.canPurchase -> "Subscribe to Premium"
                            else -> "Premium is not available yet"
                        },
                        enabled = subscription.canPurchase && !purchasing && activity != null,
                        onClick = {
                            purchasing = true
                            scope.launch { activity?.let { subscription.purchase(it) }; purchasing = false }
                        },
                    )
                    Spacer(Modifier.height(16.dp))
                    PartnersCard(state.partners)
                    Spacer(Modifier.height(14.dp))
                    SecondaryButton("Privacy Center", openPrivacyCenter, leading = Icons.Outlined.Shield)
                    LegalLinksRow(legal, onPrivacy = {
                        consent.track(ConsentFirstLayerEvent.PRIVACY_POLICY_LINK); uriHandler.openUri(legal.privacyPolicyUrl)
                    }, onImprint = {
                        consent.track(ConsentFirstLayerEvent.IMPRINT_LINK); uriHandler.openUri(legal.imprintUrl)
                    })
                }
            }
        }
    }
}

/** One side of pay or okay: title, what it means, and its button. */
@Composable
private fun ChoiceCard(title: String, text: String, button: String, onClick: () -> Unit, enabled: Boolean = true) {
    PlannerCard(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
        if (enabled) PrimaryButton(button, onClick)
        else Box(Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(28.dp)).background(PlannerColors.primaryContainer), contentAlignment = Alignment.Center) {
            Text(button, style = MaterialTheme.typography.labelLarge, color = PlannerColors.inkMuted)
        }
    }
}

/** wetter.com `pur_onboarding_partners_detail_text`: who processes what, with the partner count from the CMP. */
@Composable
private fun PartnersCard(partners: Int?) {
    PlannerCard(Modifier.fillMaxWidth(), warm = false) {
        Text(
            "ⓘ We and our partners need your consent to use your device and other technical information. " +
                "We and our up to ${partners ?: "–"} partners process personal data (such as your IP address and device information) for the following purposes:",
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(4.dp))
        ConsentPurpose.entries.forEach { PurposeRow(it) }
        Text("You can change or revoke your consent at any time in Profile → Privacy.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun LegalLinksRow(legal: LegalLinks, onPrivacy: () -> Unit, onImprint: () -> Unit) {
    if (legal.privacyPolicyUrl.isBlank() && legal.imprintUrl.isBlank()) return
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center) {
        if (legal.privacyPolicyUrl.isNotBlank()) TextButton(onClick = onPrivacy) { Text("Privacy policy", color = PlannerColors.ink) }
        if (legal.imprintUrl.isNotBlank()) TextButton(onClick = onImprint) { Text("Imprint", color = PlannerColors.ink) }
    }
}

@Composable
private fun PurposeRow(p: ConsentPurpose, trailing: (@Composable () -> Unit)? = null) {
    val t = PurposeTexts.getValue(p)
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(PlannerColors.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(t.icon, null, tint = PlannerColors.ink, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(t.title, style = MaterialTheme.typography.titleMedium)
            Text(t.text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
        }
        trailing?.let { Spacer(Modifier.width(8.dp)); it() }
    }
}

/**
 * Gives [content] an "open privacy settings" action: the CMP's own second layer (Usercentrics) when there is
 * one, otherwise the app's toggles in a sheet.
 */
@Composable
fun PrivacySettingsLauncher(consent: ConsentProvider, content: @Composable (open: () -> Unit) -> Unit) {
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    var sheet by remember { mutableStateOf(false) }
    content {
        if (consent.hasSettingsScreen && activity != null) scope.launch { consent.openSettings(activity) } else sheet = true
    }
    if (sheet) ConsentSettingsSheet(consent) { sheet = false }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConsentSettingsSheet(consent: ConsentProvider, onDismiss: () -> Unit) {
    var granted by remember { mutableStateOf(consent.state.value.granted) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Text("Privacy Center", style = MaterialTheme.typography.headlineSmall)
            Text("Turn each service on or off.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp, bottom = 8.dp))
            ConsentPurpose.entries.forEach { p ->
                val on = p in granted
                Box(Modifier.toggleable(on, role = Role.Switch) { granted = if (it) granted + p else granted - p }) {
                    PurposeRow(p) {
                        Switch(on, null, colors = plannerSwitchColors())
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // the same three choices as the Usercentrics second layer
            PrimaryButton("Accept all", { consent.acceptAll(); onDismiss() })
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton("Deny all", { consent.denyAll(); onDismiss() }, Modifier.weight(1f))
                SecondaryButton("Save choices", { consent.save(granted); onDismiss() }, Modifier.weight(1f))
            }
        }
    }
}

/** Profile → Privacy: what is allowed now, the way back into the settings, and the Premium subscription. */
@Composable
fun PrivacyCard(state: ConsentState, consent: ConsentProvider) {
    val subscription: SubscriptionProvider = koinInject()
    val premium by subscription.isPremium.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    PrivacySettingsLauncher(consent) { open ->
        PlannerCard(Modifier.fillMaxWidth()) {
            ConsentPurpose.entries.forEachIndexed { i, p ->
                if (i > 0) HorizontalDivider(color = PlannerColors.outline)
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(PurposeTexts.getValue(p).title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Text(if (state.allows(p)) "Allowed" else "Off", style = MaterialTheme.typography.bodyMedium,
                        color = if (state.allows(p)) PlannerColors.ink else PlannerColors.inkMuted)
                }
            }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Privacy settings", open, leading = Icons.Outlined.Shield)
            if (premium) {
                Spacer(Modifier.height(8.dp))
                Text("Premium · no tracking unless you switch it on" + if (subscription.isDemo) " (demo)" else "",
                    style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                TextButton(onClick = { activity?.let(subscription::manage) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (subscription.isDemo) "End demo Premium" else "Manage subscription", color = PlannerColors.ink)
                }
            }
        }
    }
}

/** Shown instead of the 3D map until the map services are allowed. */
@Composable
fun MapConsentPlaceholder(state: ConsentState, consent: ConsentProvider) {
    PrivacySettingsLauncher(consent) { open ->
        PhotoHeaderScreen(photo = R.drawable.planner_bg_detail) {
            Eyebrow("3D map")
            Text("Allow the map services?", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(16.dp))
            PlannerCard(Modifier.fillMaxWidth()) { PurposeRow(ConsentPurpose.MAP_SERVICES) }
            Spacer(Modifier.height(18.dp))
            if (state.status == ConsentState.Status.DECIDED) {
                PrimaryButton("Allow map services", { consent.save(state.granted + ConsentPurpose.MAP_SERVICES) }, leading = Icons.Outlined.Map)
                Spacer(Modifier.height(10.dp))
                SecondaryButton("Privacy settings", open, leading = Icons.Outlined.Shield)
            } else {
                Text("Make your privacy choice first.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
