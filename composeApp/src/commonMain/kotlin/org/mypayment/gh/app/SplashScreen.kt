package org.mypayment.gh.app

import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.app_name
import paymentapp.core.designsystem.generated.resources.app_tagline
import org.jetbrains.compose.resources.stringResource
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mypayment.gh.core.designsystem.MLGradientBackground
import com.mypayment.gh.core.designsystem.MLIconCircle
import com.mypayment.gh.core.designsystem.MLinkColors
import com.mypayment.gh.core.designsystem.MLinkIcons
import com.mypayment.gh.core.designsystem.MLinkSpacing
import com.mypayment.gh.core.designsystem.MLinkTypography
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onComplete: () -> Unit) {
    var visible by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.background == MLinkColors.Dark900
    val subtitleColor = if (isDark) MLinkColors.Green400 else MLinkColors.Green100

    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.35f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "logoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "logoAlpha"
    )
    val titleAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 400, delayMillis = 350),
        label = "titleAlpha"
    )
    val titleOffset by animateDpAsState(
        targetValue = if (visible) 0.dp else 20.dp,
        animationSpec = tween(durationMillis = 400, delayMillis = 350),
        label = "titleOffset"
    )
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 400, delayMillis = 550),
        label = "subtitleAlpha"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(2200)
        onComplete()
    }

    MLGradientBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Large)
            ) {
                MLIconCircle(
                    size = 88.dp,
                    backgroundColor = MLinkColors.White,
                    modifier = Modifier
                        .scale(logoScale)
                        .alpha(logoAlpha)
                ) {
                    Icon(
                        painter = MLinkIcons.Send(),
                        contentDescription = null,
                        tint = MLinkColors.Green500,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MLinkSpacing.Small)
                ) {
                    Text(
                        text = stringResource(Res.string.app_name),
                        style = MLinkTypography.Heading1.copy(color = Color.White),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .alpha(titleAlpha)
                            .offset(y = titleOffset)
                    )
                    Text(
                        text = stringResource(Res.string.app_tagline),
                        style = MLinkTypography.Body.copy(color = subtitleColor),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.alpha(subtitleAlpha)
                    )
                }
            }
        }
    }
}
