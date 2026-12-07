package com.example.pcremote.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pcremote.R
import com.example.pcremote.model.PcStatusState
import com.example.pcremote.model.ServerOs
import com.example.pcremote.ui.theme.LocalExpressiveSemanticColors

private fun curvedBottomBannerShape(curveDepthPx: Float) = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val edgeY = (h - curveDepthPx).coerceAtLeast(0f)
    val controlY = h + curveDepthPx

    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, edgeY)
    quadraticTo(w / 2f, controlY, 0f, edgeY)
    close()
}

@Composable
fun HostStatusHeader(
    status: PcStatusState,
    modifier: Modifier = Modifier,
    bannerHeight: Dp = 246.dp
) {
    val density = LocalDensity.current
    val curvePx = with(density) { 46.dp.toPx() }
    val semanticColors = LocalExpressiveSemanticColors.current

    val statusColor by animateColorAsState(
        targetValue = if (status.isOnline) semanticColors.statusOnline else semanticColors.statusOffline,
        animationSpec = tween(durationMillis = 300),
        label = "HostOnlineStatusColor"
    )

    val statusLabel = if (status.isOnline) {
        stringResource(R.string.status_online)
    } else {
        stringResource(R.string.status_offline)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .clip(curvedBottomBannerShape(curvePx))
            .testTag("host_status_header")
    ) {
        AnimatedContent(
            targetState = status.lastKnownOs,
            transitionSpec = {
                fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
            },
            label = "OsWallpaperTransition",
            modifier = Modifier.fillMaxSize()
        ) { os ->
            OsWallpaperArtwork(
                os = os,
                isOnline = status.isOnline,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = status.lastKnownOs.displayName,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.28f),
                        offset = Offset(0f, 3f),
                        blurRadius = 10f
                    )
                ),
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.testTag("host_os_title")
            )

            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.28f),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(statusColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = statusColor,
                        modifier = Modifier.testTag("host_status_label")
                    )
                }
            }
        }
    }
}

@Composable
private fun OsWallpaperArtwork(
    os: ServerOs,
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (os) {
            ServerOs.WINDOWS_11 -> drawWindows11Bloom()
            ServerOs.WINDOWS_10 -> drawWindows10Hero()
            ServerOs.LINUX -> drawLinuxAurora()
            ServerOs.MACOS -> drawMacOsWaves()
        }

        // Subtle darkening scrim for readability, slightly deeper when offline
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = if (isOnline) 0.10f else 0.20f),
                    Color.Black.copy(alpha = if (isOnline) 0.18f else 0.30f)
                )
            )
        )
    }
}

private fun DrawScope.drawWindows11Bloom() {
    val w = size.width
    val h = size.height

    // Soft cool mist backdrop like Windows 11 default bloom
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFC5D8EC),
                Color(0xFF9CBEE3),
                Color(0xFF4778C7)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    // Back deep cobalt bloom swirl
    val backPetal = Path().apply {
        moveTo(w * 0.14f, h * 0.85f)
        cubicTo(w * 0.08f, h * 0.25f, w * 0.45f, h * -0.05f, w * 0.72f, h * 0.18f)
        cubicTo(w * 0.92f, h * 0.36f, w * 0.92f, h * 0.82f, w * 0.65f, h * 1.05f)
        lineTo(w * 0.15f, h * 1.05f)
        close()
    }
    drawPath(
        path = backPetal,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF0057D9), Color(0xFF062E8A)),
            center = Offset(w * 0.52f, h * 0.52f),
            radius = w * 0.58f
        )
    )

    // Mid-layer luminous royal blue ribbon
    val midPetal = Path().apply {
        moveTo(w * 0.22f, h * 0.95f)
        cubicTo(w * 0.18f, h * 0.42f, w * 0.48f, h * 0.12f, w * 0.78f, h * 0.35f)
        cubicTo(w * 0.92f, h * 0.52f, w * 0.80f, h * 0.95f, w * 0.55f, h * 1.05f)
        close()
    }
    drawPath(
        path = midPetal,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF3DA6FF),
                Color(0xFF0F62FE),
                Color(0xFF003299)
            ),
            start = Offset(w * 0.3f, h * 0.15f),
            end = Offset(w * 0.7f, h * 0.95f)
        )
    )

    // Foreground bright cyan-blue folded petal
    val frontPetal = Path().apply {
        moveTo(w * 0.34f, h * 1.02f)
        cubicTo(w * 0.28f, h * 0.56f, w * 0.54f, h * 0.28f, w * 0.78f, h * 0.54f)
        cubicTo(w * 0.90f, h * 0.68f, w * 0.72f, h * 1.02f, w * 0.48f, h * 1.05f)
        close()
    }
    drawPath(
        path = frontPetal,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF66C2FF), Color(0xFF1473FF), Color(0xFF0839A8)),
            center = Offset(w * 0.54f, h * 0.58f),
            radius = w * 0.42f
        )
    )
}

private fun DrawScope.drawWindows10Hero() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF031936), Color(0xFF0A498F), Color(0xFF0F82D6)),
            start = Offset(0f, h),
            end = Offset(w, 0f)
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x994CC2FF), Color.Transparent),
            center = Offset(w * 0.72f, h * 0.38f),
            radius = w * 0.55f
        ),
        radius = w * 0.55f,
        center = Offset(w * 0.72f, h * 0.38f)
    )
}

private fun DrawScope.drawLinuxAurora() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF2C001E), Color(0xFF77216F), Color(0xFFE95420)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x99FBB13C), Color.Transparent),
            center = Offset(w * 0.28f, h * 0.65f),
            radius = w * 0.55f
        ),
        radius = w * 0.55f,
        center = Offset(w * 0.28f, h * 0.65f)
    )
}

private fun DrawScope.drawMacOsWaves() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF1D2671), Color(0xFFC33764), Color(0xFFF5AF19)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x8848C6EF), Color.Transparent),
            center = Offset(w * 0.75f, h * 0.35f),
            radius = w * 0.5f
        ),
        radius = w * 0.5f,
        center = Offset(w * 0.75f, h * 0.35f)
    )
}
