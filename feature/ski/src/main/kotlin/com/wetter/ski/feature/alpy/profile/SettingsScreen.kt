@file:Suppress("TooManyFunctions") // Settings, its rows and the privacy sheet, one file

package com.wetter.ski.feature.alpy.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.LegalLinks
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.area.BarIcon
import com.wetter.ski.feature.alpy.area.Chevron
import com.wetter.ski.feature.alpy.area.PlaceSwitcher
import com.wetter.ski.feature.alpy.area.notificationsAllowed
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonSize
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.alpyLocale
import com.wetter.ski.feature.alpy.data.AlpyNotification
import com.wetter.ski.feature.alpy.home.HomeSection
import com.wetter.ski.feature.alpy.home.ListCard
import com.wetter.ski.feature.alpy.home.QuietLine
import com.wetter.ski.feature.alpy.home.RowDivider
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.PageEnding
import com.wetter.ski.feature.alpy.visual.SnowPage
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

/**
 * Settings (part-7 `settings`, pushed from the Profile's gear, the only gear in the app): Notifications first (five
 * switches), then Your ski trip, App, Privacy and data. [onPlanned] opens a page that is not designed yet by its title.
 */
@Suppress("LongMethod")
@Composable
fun SettingsScreen(onBack: () -> Unit, onPlanned: (String) -> Unit, viewModel: ProfileViewModel = koinViewModel()) {
    AlpyStatusBar()
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var place by rememberSaveable { mutableStateOf(false) }
    var privacy by rememberSaveable { mutableStateOf(false) }
    val units = stringResource(R.string.ski_alpy_units)
    val language = stringResource(R.string.ski_alpy_language)
    val dataSources = stringResource(R.string.ski_alpy_data_sources)
    val about = stringResource(R.string.ski_alpy_about)
    SnowPage(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            Row(
                Modifier.statusBarsPadding().fillMaxWidth().height(AlpyDimens.sizeTopAppBar)
                    .padding(horizontal = AlpyDimens.space4),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
            ) {
                BarIcon(
                    R.drawable.ski_alpy_ic_arrow_back,
                    stringResource(R.string.ski_alpy_back_to, stringResource(R.string.ski_alpy_nav_profile)),
                    onBack,
                )
                Text(
                    stringResource(R.string.ski_alpy_settings),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AlpyTheme.colors.title,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Column(
                Modifier.padding(horizontal = AlpyDimens.space16),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
            ) {
                NotificationsSection(state, viewModel::setNotification)
                HomeSection(stringResource(R.string.ski_alpy_your_ski_trip)) {
                    ListCard {
                        SettingsRow(
                            R.drawable.ski_alpy_ic_location_on,
                            stringResource(R.string.ski_alpy_where_you_stay),
                            state.stay?.let { stay ->
                                listOf(stay.name, stay.region).filter(String::isNotBlank).joinToString(" · ")
                            } ?: stringResource(R.string.ski_alpy_not_set),
                            onClick = { place = true },
                        )
                        RowDivider()
                        // optional, and its picker is not designed: the row shows the state and opens nothing
                        SettingsRow(
                            R.drawable.ski_alpy_ic_calendar_today,
                            stringResource(R.string.ski_alpy_ski_days),
                            stringResource(R.string.ski_alpy_not_set),
                        )
                    }
                }
                HomeSection(stringResource(R.string.ski_alpy_app)) {
                    ListCard {
                        SettingsRow(
                            R.drawable.ski_alpy_ic_tune,
                            units,
                            stringResource(R.string.ski_alpy_units_metric),
                            onClick = { onPlanned(units) },
                        )
                        RowDivider()
                        SettingsRow(
                            R.drawable.ski_alpy_ic_language,
                            language,
                            alpyLocale().let { locale ->
                                locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
                            },
                            onClick = { if (!openLanguageSettings(context)) onPlanned(language) },
                        )
                    }
                }
                HomeSection(stringResource(R.string.ski_alpy_privacy_and_data)) {
                    ListCard {
                        PrivacyRow(state.measuring) { privacy = true }
                        RowDivider()
                        SettingsRow(
                            R.drawable.ski_alpy_ic_info,
                            dataSources,
                            stringResource(R.string.ski_alpy_data_sources_text),
                            onClick = { onPlanned(dataSources) },
                        )
                        RowDivider()
                        SettingsRow(
                            R.drawable.ski_alpy_ic_resorts,
                            about,
                            stringResource(R.string.ski_alpy_version, appVersion(context)),
                            onClick = { onPlanned(about) },
                        )
                    }
                }
            }
            PageEnding(Modifier.padding(top = AlpyDimens.space8))
        }
    }
    val around = viewModel.stayArea()
    if (place && around != null) {
        PlaceSwitcher(
            resort = around,
            currentStay = state.stay?.name,
            onSave = {
                viewModel.setStay(it)
                place = false
            },
            onDismiss = { place = false },
        )
    }
    if (privacy) {
        PrivacySheet(
            measuring = state.measuring,
            onAccept = viewModel::acceptPrivacy,
            onDeny = viewModel::denyPrivacy,
            onClose = { privacy = false },
        )
    }
}

/**
 * "Notifications": the five pushes, the whole row toggles. While Android does not let Alpy notify, the card "Alerts
 * can't reach you" stands first and the switches are unavailable; its button asks Android (13+) or opens its settings.
 */
@Composable
private fun NotificationsSection(state: ProfileUiState, onToggle: (AlpyNotification, Boolean) -> Unit) {
    val allowed = notificationsAllowed()
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) openNotificationSettings(context)
    }
    HomeSection(stringResource(R.string.ski_alpy_notifications)) {
        if (!allowed) {
            ListCard {
                Column(
                    Modifier.padding(AlpyDimens.space16),
                    verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
                        Text(
                            stringResource(R.string.ski_alpy_alerts_blocked),
                            style = MaterialTheme.typography.titleLarge,
                            color = AlpyTheme.colors.title,
                        )
                        Text(
                            stringResource(R.string.ski_alpy_alerts_blocked_text),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlpyTheme.colors.onSurfaceSecondary,
                        )
                    }
                    AlpyButton(
                        stringResource(R.string.ski_alpy_brief_turn_on_notifications),
                        {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                openNotificationSettings(context)
                            }
                        },
                        size = AlpyButtonSize.M,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        ListCard {
            NOTIFICATIONS.forEachIndexed { i, row ->
                if (i > 0) RowDivider(inset = DIVIDER_INSET)
                SwitchRow(row, checked = state.isOn(row.notification), enabled = allowed) { on ->
                    onToggle(row.notification, on)
                }
            }
        }
    }
}

private data class NotificationRow(
    val notification: AlpyNotification,
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int,
    @param:StringRes val line: Int,
)

private val NOTIFICATIONS = listOf(
    NotificationRow(
        AlpyNotification.EVENING_BRIEF,
        R.drawable.ski_alpy_ic_dark_mode,
        R.string.ski_alpy_push_evening,
        R.string.ski_alpy_push_evening_text,
    ),
    NotificationRow(
        AlpyNotification.MORNING_UPDATE,
        R.drawable.ski_alpy_ic_sunrise,
        R.string.ski_alpy_push_morning,
        R.string.ski_alpy_push_morning_text,
    ),
    NotificationRow(
        AlpyNotification.LIFT_CLOSURES,
        R.drawable.ski_alpy_ic_lift,
        R.string.ski_alpy_push_closures,
        R.string.ski_alpy_push_closures_text,
    ),
    NotificationRow(
        AlpyNotification.LAST_LIFT,
        R.drawable.ski_alpy_ic_schedule,
        R.string.ski_alpy_lastlift_title,
        R.string.ski_alpy_push_lastlift_text,
    ),
    NotificationRow(
        AlpyNotification.STREAK_REMINDER,
        R.drawable.ski_alpy_ic_play_arrow,
        R.string.ski_alpy_push_streak,
        R.string.ski_alpy_push_streak_text,
    ),
)

/** A switch row: the library two-line list item with the Switch trailing; the whole row toggles. */
@Composable
private fun SwitchRow(row: NotificationRow, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    SettingsRow(
        row.icon,
        stringResource(row.title),
        stringResource(row.line),
        Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
        enabled = enabled,
    ) {
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.secondary,
                checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline,
            ),
        )
    }
}

/**
 * A settings row (kit-settings-row): the icon in title ink, the name over its line, then [trailing] (the chevron of a
 * row that opens something, or a switch). Without [onClick] and trailing it shows a state and opens nothing.
 */
@Suppress("LongParameterList")
@Composable
internal fun SettingsRow(
    @DrawableRes icon: Int,
    title: String,
    line: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = { if (onClick != null) Chevron() },
) {
    val ink = if (enabled) 1f else DISABLED
    Row(
        modifier.fillMaxWidth().heightIn(min = ROW)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        AlpyIcon(icon, tint = AlpyTheme.colors.title.copy(alpha = ink))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space2)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = ink),
            )
            Text(
                line,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = ink),
            )
        }
        trailing()
    }
}

/** "Privacy choices" with what is chosen now ("Measuring app use: allowed"); opens the privacy sheet. */
@Composable
internal fun PrivacyRow(measuring: Boolean?, onClick: () -> Unit) {
    SettingsRow(
        R.drawable.ski_alpy_ic_lock,
        stringResource(R.string.ski_alpy_privacy_choices),
        stringResource(
            when (measuring) {
                true -> R.string.ski_alpy_measuring_allowed
                false -> R.string.ski_alpy_measuring_not_allowed
                null -> R.string.ski_alpy_measuring_undecided
            },
        ),
        onClick = onClick,
    )
}

/**
 * The privacy sheet opened from Settings or the Profile (kit/privacy-sheet.md, `kit-privacy-sheet--settings`): the
 * onboarding's copy and two equal Filled buttons, with the handle and one line saying the choice of now. Dismissable:
 * dragging it down changes nothing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PrivacySheet(measuring: Boolean?, onAccept: () -> Unit, onDeny: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val legal: LegalLinks = koinInject()
    val policy = stringResource(R.string.ski_alpy_privacy_policy)
    val link = MaterialTheme.colorScheme.primary
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            Modifier.padding(horizontal = AlpyDimens.space24).navigationBarsPadding()
                .padding(bottom = AlpyDimens.space24),
        ) {
            Text(
                stringResource(R.string.ski_alpy_privacy_title),
                style = MaterialTheme.typography.headlineSmall,
                color = AlpyTheme.colors.title,
            )
            Text(
                buildAnnotatedString {
                    append(stringResource(R.string.ski_alpy_privacy_text))
                    append(" ")
                    withStyle(
                        SpanStyle(
                            color = link,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                        ),
                    ) { append(policy) }
                },
                style = MaterialTheme.typography.bodyLarge,
                color = AlpyTheme.colors.onSurfaceSecondary,
                modifier = Modifier.padding(top = AlpyDimens.space12).clickable(onClickLabel = policy) {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, legal.privacyPolicyUrl.toUri())
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                },
            )
            if (measuring != null) {
                QuietLine(
                    R.drawable.ski_alpy_ic_check_circle,
                    stringResource(
                        if (measuring) {
                            R.string.ski_alpy_measuring_now_allowed
                        } else {
                            R.string.ski_alpy_measuring_now_not
                        },
                    ),
                    Modifier.padding(top = AlpyDimens.space16),
                )
            }
            Spacer(Modifier.height(AlpyDimens.space32))
            Row(horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
                AlpyButton(
                    stringResource(R.string.ski_alpy_privacy_deny),
                    {
                        onDeny()
                        onClose()
                    },
                    size = AlpyButtonSize.M,
                    modifier = Modifier.weight(1f),
                )
                AlpyButton(
                    stringResource(R.string.ski_alpy_privacy_accept),
                    {
                        onAccept()
                        onClose()
                    },
                    size = AlpyButtonSize.M,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Android's per-app language page (13+); false where the system has none. */
private fun openLanguageSettings(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APP_LOCALE_SETTINGS, "package:${context.packageName}".toUri())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.isSuccess

private fun openNotificationSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

/** The app's version name ("1.0"). */
@Suppress("DEPRECATION") // the overload with flags exists from Android 13 only
private fun appVersion(context: Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()

private val ROW = 72.dp
private val DIVIDER_INSET = 56.dp
private const val DISABLED = 0.38f
