package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ArabicTextUtils
import com.example.data.model.RevelationType
import com.example.ui.theme.AmiriFontFamily

@Composable
fun SurahNumberBadge(
  number: Int,
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val goldColor = MaterialTheme.colorScheme.secondary
  val fillColor =
    if (highlighted) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)

  Box(
    modifier = modifier.size(44.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(42.dp)) {
      val side = size.minDimension * 0.66f
      val topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f)
      drawRect(color = fillColor, topLeft = topLeft, size = Size(side, side))
      drawRect(
        color = if (highlighted) primaryColor else goldColor,
        topLeft = topLeft,
        size = Size(side, side),
        style = Stroke(width = 1.6.dp.toPx()),
      )
      rotate(degrees = 45f) {
        drawRect(color = fillColor, topLeft = topLeft, size = Size(side, side))
        drawRect(
          color = primaryColor.copy(alpha = 0.78f),
          topLeft = topLeft,
          size = Size(side, side),
          style = Stroke(width = 1.5.dp.toPx()),
        )
      }
    }
    Text(
      text = ArabicTextUtils.toArabicDigits(number),
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun SurahOrnamentalHeader(
  surahName: String,
  revelationType: RevelationType,
  ayahCount: Int,
  startJuz: Int,
  showBismillah: Boolean,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val containerStart = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
  val containerEnd = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(Brush.linearGradient(listOf(containerStart, containerEnd)))
        .border(
          width = 1.2.dp,
          color = secondary.copy(alpha = 0.55f),
          shape = RoundedCornerShape(22.dp),
        )
        .padding(horizontal = 20.dp, vertical = 18.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = "سُورَةُ $surahName",
      style =
        MaterialTheme.typography.displaySmall.copy(
          fontFamily = AmiriFontFamily,
          fontSize = 28.sp,
          fontWeight = FontWeight.Bold,
        ),
      color = primary,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(6.dp))

    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MetadataPill(
        text =
          if (revelationType == RevelationType.MECCAN) stringResource(R.string.meccan)
          else stringResource(R.string.medinan)
      )
      MetadataPill(
        text = "${ArabicTextUtils.toArabicDigits(ayahCount)} ${stringResource(R.string.ayahs_count_suffix)}"
      )
      MetadataPill(
        text = "${stringResource(R.string.juz_label)} ${ArabicTextUtils.toArabicDigits(startJuz)}"
      )
    }

    if (showBismillah) {
      Spacer(modifier = Modifier.height(14.dp))
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(1.dp)
            .background(
              Brush.horizontalGradient(
                listOf(
                  secondary.copy(alpha = 0.05f),
                  secondary.copy(alpha = 0.6f),
                  secondary.copy(alpha = 0.05f),
                )
              )
            )
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.bismillah_text),
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontFamily = AmiriFontFamily,
            fontSize = 24.sp,
            lineHeight = 40.sp,
          ),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun MetadataPill(text: String) {
  Box(
    modifier =
      Modifier.clip(RoundedCornerShape(50))
        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
        .padding(horizontal = 10.dp, vertical = 4.dp)
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
