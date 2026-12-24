package com.mypayment.gh.core.designsystem

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.change_country
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Flag and dialling code shown at the start of a phone field. Tapping it opens a country picker. */
@Composable
fun MLCountryCodeSelector(
    countryCode: String,
    dialCode: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .padding(start = MLinkSpacing.Small)
            .clip(MLinkShapes.Small)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = stringResource(Res.string.change_country),
                onClick = onClick
            )
            .padding(start = MLinkSpacing.Small, top = MLinkSpacing.Small, bottom = MLinkSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MLinkSpacing.XSmall)
    ) {
        FlagBadge(countryCode = countryCode, size = 24.dp)
        Text(
            text = dialCode,
            style = MLinkTypography.BodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Icon(
            painter = MLinkIcons.ExpandDown(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        VerticalDivider(
            modifier = Modifier.height(24.dp).width(1.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}
