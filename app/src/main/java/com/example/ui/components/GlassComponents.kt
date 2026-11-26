package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberPro
import com.example.ui.theme.LocalGlassPalette

@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
  val glass = LocalGlassPalette.current
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(glass.bgTop, glass.bgBottom)))
        .drawBehind {
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(glass.glowPrimary.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.12f),
                radius = size.width * 0.65f,
              ),
            center = Offset(size.width * 0.15f, size.height * 0.12f),
            radius = size.width * 0.65f,
          )
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(glass.glowSecondary.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.45f),
                radius = size.width * 0.7f,
              ),
            center = Offset(size.width * 0.88f, size.height * 0.45f),
            radius = size.width * 0.7f,
          )
        },
    content = content,
  )
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 22.dp,
  elevated: Boolean = false,
  accentBorder: Boolean = false,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = LocalGlassPalette.current
  val shape = RoundedCornerShape(cornerRadius)
  val borderBrush =
    if (accentBorder) {
      Brush.linearGradient(listOf(glass.accentPrimary.copy(alpha = 0.7f), glass.accentSecondary.copy(alpha = 0.7f)))
    } else {
      Brush.linearGradient(listOf(glass.glassBorder, glass.glassBorder.copy(alpha = 0.12f)))
    }

  Surface(
    modifier =
      modifier
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    shape = shape,
    color = if (elevated) glass.glassCardElevated else glass.glassCard,
    border = BorderStroke(1.dp, borderBrush),
    tonalElevation = if (elevated) 6.dp else 2.dp,
  ) {
    Column(content = content)
  }
}

enum class CalcButtonTone {
  NUMBER,
  OPERATOR,
  FUNCTION,
  CLEAR,
  EQUALS,
}

@Composable
fun CalcKeyButton(
  label: String,
  tag: String,
  tone: CalcButtonTone,
  modifier: Modifier = Modifier,
  isProLocked: Boolean = false,
  onClick: () -> Unit,
) {
  val glass = LocalGlassPalette.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.92f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
      label = "key_scale",
    )

  val shape = RoundedCornerShape(20.dp)
  val containerBrush =
    when (tone) {
      CalcButtonTone.EQUALS -> Brush.linearGradient(listOf(glass.keyEqualsStart, glass.keyEqualsEnd))
      CalcButtonTone.NUMBER -> Brush.verticalGradient(listOf(glass.keyNumberBg, glass.keyNumberBg.copy(alpha = 0.8f)))
      CalcButtonTone.OPERATOR -> Brush.verticalGradient(listOf(glass.keyOperatorBg, glass.keyOperatorBg.copy(alpha = 0.85f)))
      CalcButtonTone.FUNCTION -> Brush.verticalGradient(listOf(glass.keyFunctionBg, glass.keyFunctionBg.copy(alpha = 0.85f)))
      CalcButtonTone.CLEAR ->
        Brush.verticalGradient(
          listOf(
            MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
            MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
          )
        )
    }

  val textColor =
    when (tone) {
      CalcButtonTone.EQUALS -> Color.White
      CalcButtonTone.OPERATOR -> glass.accentSecondary
      CalcButtonTone.FUNCTION -> glass.accentPrimary
      CalcButtonTone.CLEAR -> MaterialTheme.colorScheme.error
      CalcButtonTone.NUMBER -> glass.textPrimary
    }

  val borderColor =
    when (tone) {
      CalcButtonTone.EQUALS -> Color.White.copy(alpha = 0.35f)
      CalcButtonTone.OPERATOR -> glass.accentSecondary.copy(alpha = 0.35f)
      CalcButtonTone.FUNCTION -> glass.accentPrimary.copy(alpha = 0.32f)
      CalcButtonTone.CLEAR -> MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
      CalcButtonTone.NUMBER -> glass.glassBorder
    }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(shape)
        .background(containerBrush)
        .border(1.dp, borderColor, shape)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = glass.accentPrimary),
          onClick = onClick,
        )
        .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style =
        MaterialTheme.typography.titleLarge.copy(
          fontWeight = if (tone == CalcButtonTone.NUMBER) FontWeight.SemiBold else FontWeight.Bold,
          fontSize = if (label.length > 2) 15.sp else 21.sp,
        ),
      color = textColor,
      maxLines = 1,
    )
    if (isProLocked) {
      Box(
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(5.dp)
            .size(14.dp)
            .clip(CircleShape)
            .background(AmberPro.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = "Pro feature",
          tint = AmberPro,
          modifier = Modifier.size(9.dp),
        )
      }
    }
  }
}

@Composable
fun ProBadge(label: String = "PRO", modifier: Modifier = Modifier) {
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(50))
        .background(
          Brush.horizontalGradient(
            listOf(AmberPro.copy(alpha = 0.22f), Color(0xFF9D4EDD).copy(alpha = 0.25f))
          )
        )
        .border(1.dp, AmberPro.copy(alpha = 0.55f), RoundedCornerShape(50))
        .padding(horizontal = 8.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Filled.AutoAwesome,
      contentDescription = null,
      tint = AmberPro,
      modifier = Modifier.size(11.dp),
    )
    Spacer(Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = AmberPro,
    )
  }
}
