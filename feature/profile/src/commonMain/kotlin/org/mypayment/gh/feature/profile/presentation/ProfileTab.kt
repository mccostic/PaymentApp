package org.mypayment.gh.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLHorizontalDivider
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkShapes
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import com.mypayment.gh.core.designsystem.ThemePreference
import org.koin.compose.viewmodel.koinViewModel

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

    ProfileContent(
        state = state,
        action = viewModel::sendIntent,
        modifier = modifier
    )
}

@Composable
private fun ProfileContent(
    state: ProfileState,
    action: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val fullName = listOfNotNull(state.userFirstName, state.userLastName)
        .joinToString(" ").ifBlank { "My Account" }
    val initials = listOfNotNull(
        state.userFirstName?.firstOrNull(),
        state.userLastName?.firstOrNull()
    ).joinToString("").uppercase().ifBlank { "?" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MLinkSpacing.XLarge),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(MLinkColors.Green100, shape = MLinkShapes.Circle)
                        .border(2.dp, MLinkColors.Green200, shape = MLinkShapes.Circle),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = initials, style = MLinkTypography.Heading2, color = MLinkColors.Green700)
                }
                Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
                Text(text = fullName, style = MLinkTypography.Heading3, color = MaterialTheme.colorScheme.onSurface)
                if (!state.userPhone.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.userPhone,
                        style = MLinkTypography.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MLinkSpacing.Medium),
            shape = MLinkShapes.Medium,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Column {
                ProfileRow(label = "Full name", value = fullName)
                if (!state.userPhone.isNullOrBlank()) {
                    MLHorizontalDivider()
                    ProfileRow(label = "Phone", value = state.userPhone)
                }
            }
        }

        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MLinkSpacing.Medium),
            shape = MLinkShapes.Medium,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Column {
                Text(
                    text = "Appearance",
                    style = MLinkTypography.BodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(
                        horizontal = MLinkSpacing.Medium,
                        vertical = MLinkSpacing.Small
                    )
                )
                MLHorizontalDivider()
                ThemeOption(
                    label = "Light",
                    selected = state.themePreference == ThemePreference.LIGHT,
                    onClick = { action(ProfileIntent.SetTheme(ThemePreference.LIGHT)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                ThemeOption(
                    label = "Dark",
                    selected = state.themePreference == ThemePreference.DARK,
                    onClick = { action(ProfileIntent.SetTheme(ThemePreference.DARK)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                ThemeOption(
                    label = "System default",
                    selected = state.themePreference == ThemePreference.SYSTEM,
                    onClick = { action(ProfileIntent.SetTheme(ThemePreference.SYSTEM)) }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(modifier = Modifier.fillMaxWidth().padding(MLinkSpacing.Medium)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MLinkShapes.Medium,
                color = MLinkColors.Red100,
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
                        tint = MLinkColors.Red600,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(MLinkSpacing.Small))
                    Text(text = "Sign Out", style = MLinkTypography.BodyLarge, color = MLinkColors.Red600)
                }
            }
        }
        Spacer(modifier = Modifier.height(MLinkSpacing.Medium))
    }
}

@Composable
private fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurface)
        if (selected) {
            Icon(
                painter = MLinkIcons.Check(),
                contentDescription = "Selected",
                tint = MLinkColors.Green500,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MLinkTypography.Body, color = MaterialTheme.colorScheme.onSurface)
    }
}
