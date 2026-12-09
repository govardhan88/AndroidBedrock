package com.govi.androidbedrock.feature.demo.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.govi.androidbedrock.core.sdui.model.SduiBadgeVariant
import com.govi.androidbedrock.core.sdui.plugin.SduiRenderContext
import com.govi.androidbedrock.core.ui.component.badge.StatusBadge
import com.govi.androidbedrock.core.ui.component.badge.StatusVariant
import com.govi.androidbedrock.core.ui.component.card.AppCard
import com.govi.androidbedrock.core.ui.component.card.CardVariant
import com.govi.androidbedrock.core.ui.theme.spacing
import com.govi.androidbedrock.feature.demo.presentation.sdui.MetricTileNode

@Composable
internal fun MetricTilePluginContent(
    tile: MetricTileNode,
    context: SduiRenderContext,
) {
    val spacing = MaterialTheme.spacing
    AppCard(variant = CardVariant.Filled) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                Text(
                    text = context.resolveText(tile.label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = context.resolveText(tile.value),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            tile.badge?.let { badgeText ->
                val statusVariant =
                    when (tile.badgeVariant) {
                        SduiBadgeVariant.Success -> StatusVariant.Success
                        SduiBadgeVariant.Warning -> StatusVariant.Warning
                        SduiBadgeVariant.Error -> StatusVariant.Error
                        SduiBadgeVariant.Info -> StatusVariant.Info
                        SduiBadgeVariant.Neutral -> StatusVariant.Neutral
                    }
                StatusBadge(
                    text = context.resolveText(badgeText),
                    variant = statusVariant,
                )
            }
        }
    }
}
