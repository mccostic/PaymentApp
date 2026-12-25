package com.mypayment.gh.core.designsystem

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@Composable
fun FlagBadge(
    countryCode: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    if (countryCode.length != 2) return
    AsyncImage(
        // Large badges need a larger image to stay sharp.
        model = "https://flagcdn.com/w${if (size > 32.dp) 160 else 40}/${countryCode.lowercase()}.png",
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
    )
}
