package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.OracleStrings
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.EtherealAmethyst
import com.example.ui.theme.MistLavender
import com.example.ui.theme.SurfaceGlass

@Composable
fun NocturneTopBar(
    strings: OracleStrings,
    isMuted: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Language toggle (minimum 48dp touch target)
        Surface(
            onClick = onToggleLanguage,
            shape = RoundedCornerShape(24.dp),
            color = SurfaceGlass,
            border = BorderStroke(1.dp, EtherealAmethyst.copy(alpha = 0.42f)),
            modifier = Modifier.testTag("language_toggle_button")
        ) {
            Box(
                modifier = Modifier
                    .size(width = 56.dp, height = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.languageToggleLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MistLavender
                )
            }
        }

        // Audio mute toggle (minimum 48dp IconButton target)
        Surface(
            shape = CircleShape,
            color = SurfaceGlass,
            border = BorderStroke(1.dp, EtherealAmethyst.copy(alpha = 0.42f))
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("mute_toggle_button")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                    contentDescription = if (isMuted) strings.unmuteDescription else strings.muteDescription,
                    tint = if (isMuted) ElectricOrchid.copy(alpha = 0.55f) else ElectricOrchid,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
