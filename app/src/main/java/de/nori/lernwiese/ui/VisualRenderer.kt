package de.nori.lernwiese.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nori.lernwiese.model.AreaId
import de.nori.lernwiese.model.Visual

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualRenderer(
    visual: Visual,
    area: AreaId,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth().heightIn(min = 230.dp),
        contentAlignment = Alignment.Center
    ) {
        when (visual) {
            is Visual.Count -> ObjectGrid(
                emoji = visual.emoji,
                count = visual.count,
                columns = if (visual.count > 5) 4 else 3,
                emojiSize = 48
            )

            is Visual.Compare -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompareGroup(
                    label = "Links",
                    emoji = visual.leftEmoji,
                    count = visual.leftCount,
                    area = area,
                    modifier = Modifier.weight(1f)
                )
                CompareGroup(
                    label = "Rechts",
                    emoji = visual.rightEmoji,
                    count = visual.rightCount,
                    area = area,
                    modifier = Modifier.weight(1f)
                )
            }

            is Visual.Partial -> PartialGroup(
                emoji = visual.emoji,
                shown = visual.shown,
                total = visual.total,
                area = area
            )

            is Visual.Pattern -> FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                visual.items.forEach { EmojiText(it, size = 46) }
                if (visual.trailingQuestion) EmojiText("❓", size = 46)
            }

            is Visual.Groups -> GroupsVisual(
                emoji = visual.emoji,
                groups = visual.groups,
                perGroup = visual.perGroup,
                area = area
            )

            is Visual.Letter -> Surface(
                shape = CircleShape,
                color = areaSoftColor(area),
                border = BorderStroke(2.dp, areaColor(area).copy(alpha = 0.35f))
            ) {
                Text(
                    text = visual.text,
                    modifier = Modifier.padding(horizontal = 44.dp, vertical = 12.dp),
                    fontFamily = FredokaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 116.sp,
                    lineHeight = 124.sp,
                    color = NoriColors.Ink,
                    textAlign = TextAlign.Center
                )
            }

            is Visual.Word -> Text(
                text = visual.text,
                fontFamily = FredokaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 66.sp,
                lineHeight = 74.sp,
                color = NoriColors.Ink,
                textAlign = TextAlign.Center
            )

            is Visual.Picture -> EmojiText(visual.emoji, size = 116)

            is Visual.Row -> FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                visual.items.forEach { EmojiText(it, size = 50) }
                if (visual.trailingQuestion) EmojiText("❓", size = 50)
            }

            Visual.None -> Unit
        }
    }
}

@Composable
private fun ObjectGrid(
    emoji: String,
    count: Int,
    columns: Int,
    emojiSize: Int
) {
    val rows = (count + columns - 1) / columns
    Column(
        verticalArrangement = Arrangement.spacedBy(0.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(rows) { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(columns) { column ->
                    val index = row * columns + column
                    if (index < count) {
                        Box(
                            modifier = Modifier.size((emojiSize * 1.25f).dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmojiText(emoji, size = emojiSize)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareGroup(
    label: String,
    emoji: String,
    count: Int,
    area: AreaId,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = areaSoftColor(area),
        border = BorderStroke(1.dp, areaColor(area).copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = NoriColors.Ink)
            ObjectGrid(
                emoji = emoji,
                count = count,
                columns = if (count > 4) 3 else 2,
                emojiSize = 34
            )
        }
    }
}

@Composable
private fun PartialGroup(
    emoji: String,
    shown: Int,
    total: Int,
    area: AreaId
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            if (index < shown) {
                EmojiText(emoji, size = 50)
            } else {
                Surface(
                    modifier = Modifier.size(62.dp),
                    shape = CircleShape,
                    color = areaSoftColor(area),
                    border = BorderStroke(2.dp, areaColor(area).copy(alpha = 0.55f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "?",
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp,
                            color = NoriColors.Ink
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroupsVisual(
    emoji: String,
    groups: Int,
    perGroup: Int,
    area: AreaId
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(groups) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = areaSoftColor(area),
                border = BorderStroke(1.dp, areaColor(area).copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(perGroup) {
                        EmojiText(emoji, size = 34)
                    }
                }
            }
        }
    }
}
