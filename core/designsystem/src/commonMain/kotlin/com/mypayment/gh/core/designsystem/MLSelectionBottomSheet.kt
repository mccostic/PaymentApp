package com.mypayment.gh.core.designsystem

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.done
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** An option that can be listed in a selection bottom sheet. */
interface SelectableItem {
    val id: String
    /** The option's name. Composable so that it can be translated. */
    @Composable
    fun displayName(): String

    /** Optional second line under [displayName]. */
    val supportingText: String? get() = null

    /** Optional short value shown at the end of the row, such as a dialling code. */
    val trailingText: String? get() = null
}

/**
 * Bottom sheet for picking one option. Picking a row reports it straight away.
 *
 * Pass [leading] to show an icon, flag or avatar at the start of each row.
 *
 * ```
 * MLSingleSelectBottomSheet(
 *     title = "Select country",
 *     items = countries,
 *     selectedId = country.id,
 *     onItemSelected = { ... },
 *     onDismiss = { ... },
 *     leading = { FlagBadge(countryCode = it.isoCode, size = 32.dp) }
 * )
 * ```
 */
@Composable
fun <T : SelectableItem> MLSingleSelectBottomSheet(
    title: String,
    items: List<T>,
    onItemSelected: (T) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    selectedId: String? = null,
    leading: (@Composable (T) -> Unit)? = null
) {
    SelectionSheet(title = title, onDismiss = onDismiss, modifier = modifier) {
        OptionList(items = items) { item ->
            val selected = item.id == selectedId
            OptionRow(
                item = item,
                selected = selected,
                leading = leading,
                modifier = Modifier.selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = { onItemSelected(item) }
                )
            ) {
                if (selected) {
                    Icon(
                        painter = MLinkIcons.Check(),
                        contentDescription = null,
                        tint = MLinkColors.Green500,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Bottom sheet for picking several options. The choice is reported only when the
 * confirm button is pressed; dismissing the sheet discards it.
 *
 * Pass [leading] to show an icon, flag or avatar at the start of each row.
 */
@Composable
fun <T : SelectableItem> MLMultiSelectBottomSheet(
    title: String,
    items: List<T>,
    selectedIds: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmText: String = stringResource(Res.string.done),
    leading: (@Composable (T) -> Unit)? = null
) {
    var draft by remember(selectedIds) { mutableStateOf(selectedIds) }

    SelectionSheet(title = title, onDismiss = onDismiss, modifier = modifier) {
        OptionList(items = items) { item ->
            val selected = item.id in draft
            OptionRow(
                item = item,
                selected = selected,
                leading = leading,
                modifier = Modifier.toggleable(
                    value = selected,
                    role = Role.Checkbox,
                    onValueChange = { checked -> draft = if (checked) draft + item.id else draft - item.id }
                )
            ) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MLinkColors.Green500,
                        checkmarkColor = MLinkColors.White,
                        uncheckedColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        MLGreenButton(
            text = confirmText,
            onClick = { onConfirm(draft) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MLinkSpacing.Large, vertical = MLinkSpacing.Small)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.outlineVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MLinkSpacing.Large)
        ) {
            Text(
                text = title,
                style = MLinkTypography.Heading3,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = MLinkSpacing.Large, vertical = MLinkSpacing.Small)
            )
            content()
        }
    }
}

@Composable
private fun <T : SelectableItem> ColumnScope.OptionList(
    items: List<T>,
    row: @Composable (T) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .weight(1f, fill = false)
            .fillMaxWidth()
            .heightIn(max = 480.dp),
        verticalArrangement = Arrangement.spacedBy(MLinkSpacing.XSmall)
    ) {
        items(items = items, key = { it.id }) { row(it) }
    }
}

@Composable
private fun <T : SelectableItem> OptionRow(
    item: T,
    selected: Boolean,
    leading: (@Composable (T) -> Unit)?,
    modifier: Modifier,
    indicator: @Composable () -> Unit
) {
    val background = if (selected) MLinkColors.Green500.copy(alpha = 0.10f) else MLinkColors.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MLinkSpacing.Medium)
            .clip(MLinkShapes.Medium)
            .background(background)
            .then(modifier)
            .heightIn(min = 56.dp)
            .padding(horizontal = MLinkSpacing.Medium, vertical = MLinkSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MLinkSpacing.Medium)
    ) {
        leading?.invoke(item)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.displayName(),
                style = MLinkTypography.BodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            item.supportingText?.let {
                Text(
                    text = it,
                    style = MLinkTypography.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item.trailingText?.let {
            Text(
                text = it,
                style = MLinkTypography.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Fixed slot so that rows do not shift when the indicator appears.
        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) { indicator() }
    }
}
