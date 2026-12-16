package de.nori.lernwiese.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nori.lernwiese.R
import de.nori.lernwiese.model.AreaId
import de.nori.lernwiese.model.SkillState

@Composable
fun PikachuArt(
    modifier: Modifier = Modifier,
    contentDescription: String = "Pikachu, Noris Begleiter"
) {
    Image(
        painter = painterResource(R.drawable.pikachu),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = NoriColors.Paper,
    tint: Color = NoriColors.Ink,
    size: Dp = 64.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    RoundIconButton(
        icon = Icons.Rounded.ArrowBack,
        contentDescription = "Zurück",
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun AudioButton(onClick: () -> Unit, modifier: Modifier = Modifier, background: Color = NoriColors.Yellow) {
    RoundIconButton(
        icon = Icons.Rounded.VolumeUp,
        contentDescription = "Anweisung noch einmal anhören",
        onClick = onClick,
        modifier = modifier,
        background = background
    )
}

@Composable
fun ParentAreaButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = NoriColors.Paper.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, NoriColors.CreamDark),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = NoriColors.InkSoft,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Für Erwachsene",
                style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                color = NoriColors.InkSoft
            )
        }
    }
}

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    color: Color = NoriColors.Paper,
    borderColor: Color = NoriColors.CreamDark,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(30.dp),
        color = color,
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        Box(modifier = Modifier.padding(20.dp)) { content() }
    }
}

@Composable
fun TopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    onAudio: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    audioBackground: Color = NoriColors.Yellow,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onBack != null) {
            BackButton(onClick = onBack)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onAudio != null) {
            AudioButton(onClick = onAudio, background = audioBackground)
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = NoriColors.Yellow,
    contentColor: Color = NoriColors.Ink,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = NoriColors.CreamDark,
            disabledContentColor = NoriColors.InkFaint
        )
    ) {
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center
        )
    }
}

fun areaIcon(area: AreaId): ImageVector = when (area) {
    AreaId.NUMBERS -> Icons.Rounded.Calculate
    AreaId.LETTERS -> Icons.Rounded.MenuBook
    AreaId.WRITING -> Icons.Rounded.Edit
    AreaId.THINKING -> Icons.Rounded.Lightbulb
}

@Composable
fun AreaIcon(area: AreaId, modifier: Modifier = Modifier, tint: Color = areaOnColor(area)) {
    Icon(
        imageVector = areaIcon(area),
        contentDescription = null,
        tint = tint,
        modifier = modifier
    )
}

@Composable
fun SkillStateChip(state: SkillState) {
    val (bg, fg) = when (state) {
        SkillState.MASTERED -> NoriColors.SuccessSoft to NoriColors.Success
        SkillState.PRACTICING -> NoriColors.YellowSoft to NoriColors.Ink
        SkillState.NEW -> NoriColors.CreamDark to NoriColors.InkSoft
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = state.label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
            color = fg
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        modifier = modifier.padding(top = 4.dp, bottom = 6.dp),
        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
        color = NoriColors.InkSoft,
        letterSpacing = 1.2.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun EmojiText(emoji: String, modifier: Modifier = Modifier, size: Int = 64) {
    Text(
        text = emoji,
        modifier = modifier,
        fontSize = size.sp,
        lineHeight = (size * 1.12f).sp,
        textAlign = TextAlign.Center
    )
}
