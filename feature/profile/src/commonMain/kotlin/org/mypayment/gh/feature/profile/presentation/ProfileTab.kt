package org.mypayment.gh.feature.profile.presentation

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.ErrorDialogHost
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.ThemePreference
import com.mypayment.gh.core.mvi.toUserMessage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.about_us
import paymentapp.core.designsystem.generated.resources.account
import paymentapp.core.designsystem.generated.resources.account_limits
import paymentapp.core.designsystem.generated.resources.account_verified
import paymentapp.core.designsystem.generated.resources.appearance
import paymentapp.core.designsystem.generated.resources.approved
import paymentapp.core.designsystem.generated.resources.copy_phone
import paymentapp.core.designsystem.generated.resources.get_help
import paymentapp.core.designsystem.generated.resources.my_account
import paymentapp.core.designsystem.generated.resources.notifications
import paymentapp.core.designsystem.generated.resources.section_profile
import paymentapp.core.designsystem.generated.resources.section_support
import paymentapp.core.designsystem.generated.resources.security_settings
import paymentapp.core.designsystem.generated.resources.sign_out
import paymentapp.core.designsystem.generated.resources.theme_dark
import paymentapp.core.designsystem.generated.resources.theme_light
import paymentapp.core.designsystem.generated.resources.theme_system
import paymentapp.core.designsystem.generated.resources.verification_status

private val GreenHeaderTop = Color(0xFF14532D)
private val GreenHeaderBottom = Color(0xFF052E16)

@Composable
fun ProfileTab(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: ProfileViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProfileEffect.NavigateToLogin -> onLogout()
            }
        }
    }

    ProfileContent(state = state, action = viewModel::sendIntent, modifier = modifier)

    ErrorDialogHost(events = viewModel.commonEffect) { it.toUserMessage() }
}

@Composable
private fun ProfileContent(
    state: ProfileState,
    action: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val fullName = listOfNotNull(state.userFirstName, state.userLastName)
        .joinToString(" ").ifBlank { stringResource(Res.string.my_account) }
    val initials = listOfNotNull(
        state.userFirstName?.firstOrNull(),
        state.userLastName?.firstOrNull()
    ).joinToString("").uppercase().ifBlank { "?" }
    val phone = state.userPhone.orEmpty()

    var appearanceExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        ProfileHeader(initials = initials, fullName = fullName, phone = phone)

        Spacer(modifier = Modifier.height(MLinkSpacing.Large))

        SectionLabel(stringResource(Res.string.section_profile))
        Spacer(modifier = Modifier.height(6.dp))

        MenuCard(
            modifier = Modifier.padding(horizontal = MLinkSpacing.Medium)
        ) {
            MenuRow(
                icon = MLinkIcons.User(),
                label = stringResource(Res.string.account),
                subtitle = stringResource(Res.string.account_verified),
                subtitleColor = MLinkColors.Green500
            )
            RowDivider()
            MenuRow(
                icon = MLinkIcons.CheckCircle(),
                label = stringResource(Res.string.verification_status),
                subtitle = stringResource(Res.string.approved),
                subtitleColor = MLinkColors.Green500
            )
            RowDivider()
            MenuRow(
                icon = MLinkIcons.CreditCard(),
                label = stringResource(Res.string.account_limits)
            )
            RowDivider()
            MenuRow(
                icon = MLinkIcons.Settings(),
                label = stringResource(Res.string.appearance),
                subtitle = when (state.themePreference) {
                    ThemePreference.LIGHT -> stringResource(Res.string.theme_light)
                    ThemePreference.DARK -> stringResource(Res.string.theme_dark)
                    ThemePreference.SYSTEM -> stringResource(Res.string.theme_system)
                },
                trailingIcon = if (appearanceExpanded) MLinkIcons.ExpandUp() else MLinkIcons.ExpandDown(),
                onClick = { appearanceExpanded = !appearanceExpanded }
            )
            AnimatedVisibility(visible = appearanceExpanded) {
                Column {
                    RowDivider()
                    ThemeRow(
                        label = stringResource(Res.string.theme_light),
                        selected = state.themePreference == ThemePreference.LIGHT,
                        onClick = { action(ProfileIntent.SetTheme(ThemePreference.LIGHT)) }
                    )
                    RowDivider()
                    ThemeRow(
                        label = stringResource(Res.string.theme_dark),
                        selected = state.themePreference == ThemePreference.DARK,
                        onClick = { action(ProfileIntent.SetTheme(ThemePreference.DARK)) }
                    )
                    RowDivider()
                    ThemeRow(
                        label = stringResource(Res.string.theme_system),
                        selected = state.themePreference == ThemePreference.SYSTEM,
                        onClick = { action(ProfileIntent.SetTheme(ThemePreference.SYSTEM)) }
                    )
                }
            }
            RowDivider()
            MenuRow(icon = MLinkIcons.Shield(), label = stringResource(Res.string.security_settings))
            RowDivider()
            MenuRow(icon = MLinkIcons.Bell(), label = stringResource(Res.string.notifications))
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.Large))

        SectionLabel(stringResource(Res.string.section_support))
        Spacer(modifier = Modifier.height(6.dp))

        MenuCard(
            modifier = Modifier.padding(horizontal = MLinkSpacing.Medium)
        ) {
            MenuRow(icon = MLinkIcons.Phone(), label = stringResource(Res.string.about_us))
            RowDivider()
            MenuRow(icon = MLinkIcons.Mobile(), label = stringResource(Res.string.get_help))
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.XLarge))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MLinkSpacing.Medium),
            shape = MLinkShapes.Medium,
            color = MaterialTheme.colorScheme.surface,
            onClick = { action(ProfileIntent.Logout) }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.Medium),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = MLinkIcons.ArrowLeft(),
                    contentDescription = null,
                    tint = MLinkColors.Red500,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                Text(
                    text = stringResource(Res.string.sign_out),
                    style = MLinkTypography.BodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MLinkColors.Red500
                )
            }
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.XLarge))
    }
}

@Composable
private fun ProfileHeader(initials: String, fullName: String, phone: String) {
    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900

    val headerBrush = if (isDark) {
        Brush.verticalGradient(listOf(MLinkColors.Dark800, MLinkColors.Dark900))
    } else {
        Brush.verticalGradient(listOf(GreenHeaderTop, GreenHeaderBottom))
    }

    val nameColor = if (isDark) MLinkColors.Green400 else MLinkColors.Green200
    val phonePillBg = if (isDark) MLinkColors.Green500.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.12f)
    val phoneTextColor = if (isDark) MLinkColors.Green400 else MLinkColors.Green200
    val phoneCopyTint = if (isDark) MLinkColors.Green400.copy(alpha = 0.5f) else MLinkColors.Green200.copy(alpha = 0.6f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerBrush),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(220.dp)
                .offset(x = 80.dp, y = (-40).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.04f))
                .align(Alignment.TopEnd)
        )
        Box(
            modifier = Modifier
                .size(160.dp)
                .offset(x = (-60).dp, y = 40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.04f))
                .align(Alignment.BottomStart)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(MLinkColors.Green800),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MLinkTypography.Heading2,
                    fontWeight = FontWeight.Bold,
                    color = MLinkColors.Green100
                )
            }

            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

            Text(
                text = fullName,
                style = MLinkTypography.Heading2,
                fontWeight = FontWeight.Bold,
                color = nameColor
            )

            if (phone.isNotBlank()) {
                Spacer(modifier = Modifier.height(MLinkSpacing.Small))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(phonePillBg)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = phone,
                        style = MLinkTypography.Body,
                        color = phoneTextColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        painter = MLinkIcons.Copy(),
                        contentDescription = stringResource(Res.string.copy_phone),
                        tint = phoneCopyTint,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MLinkTypography.Caption,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.padding(horizontal = 28.dp)
    )
}

@Composable
private fun MenuCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MLinkShapes.Medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column { content() }
    }
}

@Composable
private fun MenuRow(
    icon: Painter,
    label: String,
    subtitle: String? = null,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailingIcon: Painter? = null,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MLinkSpacing.Medium, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(MLinkSpacing.Medium))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MLinkTypography.Body,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(text = subtitle, style = MLinkTypography.Caption, color = subtitleColor)
            }
        }

        if (trailingIcon != null) {
            Icon(
                painter = trailingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
        } else {
            Icon(
                painter = MLinkIcons.ArrowLeft(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.size(16.dp).rotate(180f)
            )
        }
    }
}

@Composable
private fun ThemeRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 68.dp, end = MLinkSpacing.Medium, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MLinkTypography.Body,
            color = if (selected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        if (selected) {
            Icon(
                painter = MLinkIcons.Check(),
                contentDescription = null,
                tint = MLinkColors.Green500,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 0.5.dp,
        modifier = Modifier.padding(start = 68.dp)
    )
}
