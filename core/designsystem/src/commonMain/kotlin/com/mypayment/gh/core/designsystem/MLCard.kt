package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MLCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val surface = MaterialTheme.colorScheme.surface
    if (onClick == null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MLinkShapes.Medium,
            color = surface,
            shadowElevation = 1.dp
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MLinkShapes.Medium,
            color = surface,
            shadowElevation = 1.dp,
            onClick = onClick
        ) {
            Column(content = content)
        }
    }
}


@Composable
fun MLCard(
    backgroundColor: Color = MLinkColors.Green50,
    borderColor: Color = MLinkColors.Green200,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    paddingValues: PaddingValues = PaddingValues(MLinkSpacing.MediumLarge),
            content: @Composable ColumnScope.() -> Unit,
) {
    val baseModifier = modifier
        .fillMaxWidth()
        .border(
            width = 1.dp,
            color = borderColor,
            shape = MLinkShapes.Medium
        )

    if (onClick == null) {
        Card(
            modifier = baseModifier,
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = MLinkShapes.Medium,
            colors = CardDefaults.cardColors(
                containerColor = backgroundColor
            )
        ) {
            Column(
                modifier = Modifier.padding(paddingValues),
                content = content
            )
        }
    } else {
        Card(
            modifier = baseModifier,
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = MLinkShapes.Medium,
            colors = CardDefaults.cardColors(
                containerColor = backgroundColor
            ),
            onClick = onClick
        ) {
            Column(
                modifier = Modifier.padding(paddingValues),
                content = content
            )
        }
    }
}


