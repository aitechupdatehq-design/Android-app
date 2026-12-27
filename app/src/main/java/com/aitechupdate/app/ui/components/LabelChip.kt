package com.aitechupdate.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aitechupdate.app.ui.theme.Amber
import com.aitechupdate.app.ui.theme.Lime
import com.aitechupdate.app.ui.theme.Navy

/**
 * Honesty label chip, same brand rules as iOS and the website:
 *  - CONFIRMED: filled lime
 *  - RUMOUR: filled amber
 *  - REPORTED: outline only
 * Unknown label values render as a neutral outline chip rather than being hidden.
 */
@Composable
fun LabelChip(label: String, modifier: Modifier = Modifier) {
    val text = label.uppercase()
    when (label.trim()) {
        "Confirmed", "Supporter" -> ChipShell(
            modifier = modifier,
            container = Lime,
            content = Navy,
            border = null,
            text = text
        )
        "Rumour" -> ChipShell(
            modifier = modifier,
            container = Amber,
            content = Navy,
            border = null,
            text = text
        )
        "Reported" -> ChipShell(
            modifier = modifier,
            container = Color.Transparent,
            content = Lime,
            border = BorderStroke(1.dp, Lime),
            text = text
        )
        else -> ChipShell(
            modifier = modifier,
            container = Color.Transparent,
            content = MaterialTheme.colorScheme.onSurfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant),
            text = text
        )
    }
}

@Composable
private fun ChipShell(
    modifier: Modifier,
    container: Color,
    content: Color,
    border: BorderStroke?,
    text: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = container,
        contentColor = content,
        border = border
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
