package com.dayline.postpole.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayline.postpole.ui.components.DaylineButtonStyle
import com.dayline.postpole.ui.components.DaylinePrimaryButton
import com.dayline.postpole.ui.theme.DaylineTheme
import com.dayline.postpole.ui.theme.InterFontFamily
import kotlinx.coroutines.delay

/**
 * Figma 00 / Splash Screen (node 15:145) with animated component 15:212
 */
@Composable
fun SplashScreen(
    reducedMotion: Boolean = false,
    onFinished: () -> Unit
) {
    val colors = DaylineTheme.colors
    var completedCount by remember { mutableIntStateOf(if (reducedMotion) 3 else 0) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            delay(450)
            onFinished()
        } else {
            delay(260)
            completedCount = 1
            delay(280)
            completedCount = 2
            delay(280)
            completedCount = 3
            delay(380)
            onFinished()
        }
    }

    val progressFraction by animateFloatAsState(
        targetValue = completedCount / 3f,
        animationSpec = tween(if (reducedMotion) 0 else 240, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1.1f))
        Text(
            text = "dayline.",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 52.sp,
            letterSpacing = (-1.6).sp,
            color = colors.ink
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Small steps. Big days.",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = colors.mut
        )
        Spacer(modifier = Modifier.height(48.dp))

        Column(
            modifier = Modifier.width(300.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val steps = listOf("Plan your day", "Make progress", "Finish strong")
            steps.forEachIndexed { index, label ->
                val isDone = completedCount > index
                val boxBg by animateColorAsState(
                    targetValue = if (isDone) colors.lime else colors.line,
                    animationSpec = tween(if (reducedMotion) 0 else 200),
                    label = "splash_cb_$index"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(boxBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Text(
                                text = "✓",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 18.sp,
                                color = colors.inkDark
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = label,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (isDone) colors.mut else colors.ink
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(colors.line)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colors.lime)
                )
            }
            Text(
                text = "$completedCount of 3 complete",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = colors.mut
            )
        }

        Spacer(modifier = Modifier.weight(1.2f))
        Text(
            text = "A little better, every day.",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = colors.mut,
            modifier = Modifier.padding(bottom = 32.dp)
        )
    }
}

/**
 * Figma 01 / Onboarding - Welcome (node 12:837)
 */
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    val colors = DaylineTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 26.dp, vertical = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "dayline.",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 48.sp,
            letterSpacing = (-1.92).sp,
            color = colors.ink
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Less noise.\nMore life.",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 54.sp,
            lineHeight = 58.sp,
            letterSpacing = (-2.16).sp,
            color = colors.ink
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "A little more intention, every day.",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = colors.mut
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            contentAlignment = Alignment.Center
        ) {
            OnboardingPill(
                text = "Make time",
                bg = colors.lime,
                rotation = -12f,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            )
            OnboardingPill(
                text = "Stay focused",
                bg = colors.peach,
                rotation = 8f,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 34.dp)
            )
            OnboardingPill(
                text = "Find balance",
                bg = colors.blue,
                rotation = -8f,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        DaylinePrimaryButton(
            text = "Get started",
            onClick = onGetStarted,
            style = DaylineButtonStyle.LIME,
            pillRadius = 19.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Offline by design. Always yours.",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = colors.mut,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun OnboardingPill(
    text: String,
    bg: Color,
    rotation: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(rotation)
            .width(300.dp)
            .height(74.dp)
            .clip(RoundedCornerShape(37.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 26.sp,
            color = Color(0xFF222720)
        )
    }
}
