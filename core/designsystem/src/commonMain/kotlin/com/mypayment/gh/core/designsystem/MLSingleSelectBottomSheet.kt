package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


/**
 * Generic data item for bottom sheet selection
 */
interface SelectableItem {
    val id: String
    val displayName: String
}

/**
 * Reusable Single-Select Bottom Sheet
 *
 * Usage:
 * ```
 * val showSheet = remember { mutableStateOf(false) }
 *
 * if (showSheet.value) {
 *     MLSingleSelectBottomSheet(
 *         title = "Select Bank",
 *         items = banks,
 *         onItemSelected = { bank ->
 *             selectedBank = bank
 *             showSheet.value = false
 *         },
 *         onDismiss = { showSheet.value = false },
 *         itemContent = { bank ->
 *             // Custom content for each item
 *             BankItemContent(bank)
 *         }
 *     )
 * }
 * ```
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : SelectableItem> MLSingleSelectBottomSheet(
    title: String,
    items: List<T>,
    onItemSelected: (T) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MLinkColors.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .padding(vertical = MLinkSpacing.Medium)
                        .width(40.dp)
                        .height(4.dp)
                        .background(
                            color = MLinkColors.Gray300,
                            shape = RoundedCornerShape(2.dp)
                        )
                )
            }
        },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MLinkSpacing.Large)
        ) {
            // Title
            Text(
                text = title,
                style = MLinkTypography.Heading3,
                color = MLinkColors.Gray900,
                modifier = Modifier.padding(horizontal = MLinkSpacing.Large)
            )

            Spacer(modifier = Modifier.height(MLinkSpacing.Medium))

            // Items List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
            ) {
                items(items) { item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onItemSelected(item) }
                            .padding(
                                horizontal = MLinkSpacing.Large,
                                vertical = MLinkSpacing.Small
                            )
                    ) {
                        itemContent(item)
                    }
                }
            }
        }
    }
}



