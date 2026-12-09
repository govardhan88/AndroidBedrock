package com.govi.androidbedrock.core.sdui.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.govi.androidbedrock.core.sdui.model.BadgeNode
import com.govi.androidbedrock.core.sdui.model.ButtonNode
import com.govi.androidbedrock.core.sdui.model.CardNode
import com.govi.androidbedrock.core.sdui.model.ColumnNode
import com.govi.androidbedrock.core.sdui.model.DividerNode
import com.govi.androidbedrock.core.sdui.model.InputNode
import com.govi.androidbedrock.core.sdui.model.RowNode
import com.govi.androidbedrock.core.sdui.model.SduiAction
import com.govi.androidbedrock.core.sdui.model.SduiBadgeVariant
import com.govi.androidbedrock.core.sdui.model.SduiButtonVariant
import com.govi.androidbedrock.core.sdui.model.SduiCardVariant
import com.govi.androidbedrock.core.sdui.model.SduiNode
import com.govi.androidbedrock.core.sdui.model.SduiScreenSchema
import com.govi.androidbedrock.core.sdui.model.SduiSpacing
import com.govi.androidbedrock.core.sdui.model.SduiTextStyle
import com.govi.androidbedrock.core.sdui.model.SduiTextTone
import com.govi.androidbedrock.core.sdui.model.SduiUnknownNode
import com.govi.androidbedrock.core.sdui.model.ShimmerNode
import com.govi.androidbedrock.core.sdui.model.SpacerNode
import com.govi.androidbedrock.core.sdui.model.TextNode
import com.govi.androidbedrock.core.sdui.model.ToggleNode
import com.govi.androidbedrock.core.sdui.plugin.SduiNodePlugin
import com.govi.androidbedrock.core.sdui.plugin.SduiRenderContext
import com.govi.androidbedrock.core.sdui.state.SduiStateStore
import com.govi.androidbedrock.core.ui.component.badge.StatusBadge
import com.govi.androidbedrock.core.ui.component.badge.StatusVariant
import com.govi.androidbedrock.core.ui.component.button.AppOutlinedButton
import com.govi.androidbedrock.core.ui.component.button.PrimaryButton
import com.govi.androidbedrock.core.ui.component.button.SecondaryButton
import com.govi.androidbedrock.core.ui.component.card.AppCard
import com.govi.androidbedrock.core.ui.component.card.AppDivider
import com.govi.androidbedrock.core.ui.component.card.CardVariant
import com.govi.androidbedrock.core.ui.component.input.AppTextField
import com.govi.androidbedrock.core.ui.component.shimmer.ShimmerBox
import com.govi.androidbedrock.core.ui.theme.spacing

/**
 * Renders a complete [SduiScreenSchema] backed by `:core:ui` primitives,
 * reactive [SduiStateStore], and any feature-contributed [SduiNodePlugin]s.
 */
@Composable
fun SduiScreenRenderer(
    schema: SduiScreenSchema,
    stateStore: SduiStateStore,
    onAction: (SduiAction) -> Unit,
    modifier: Modifier = Modifier,
    nodePlugins: Set<SduiNodePlugin> = emptySet(),
    showUnknownPlaceholders: Boolean = false,
) {
    val state by stateStore.state.collectAsStateWithLifecycle()
    val pluginMap =
        remember(nodePlugins) {
            nodePlugins.associateBy { it.nodeClass }
        }

    Column(modifier = modifier.fillMaxWidth()) {
        RenderSduiNode(
            node = schema.root,
            state = state,
            stateStore = stateStore,
            onAction = onAction,
            pluginMap = pluginMap,
            showUnknownPlaceholders = showUnknownPlaceholders,
        )
    }
}

@Composable
private fun RenderSduiNode(
    node: SduiNode,
    state: Map<String, String>,
    stateStore: SduiStateStore,
    onAction: (SduiAction) -> Unit,
    pluginMap: Map<kotlin.reflect.KClass<out SduiNode>, SduiNodePlugin>,
    showUnknownPlaceholders: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!stateStore.evaluate(node.visibleWhen, state)) return

    when (node) {
        is ColumnNode ->
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .padding(node.padding.toDp()),
                verticalArrangement = Arrangement.spacedBy(node.spacing.toDp()),
            ) {
                node.children.forEach { child ->
                    RenderSduiNode(
                        node = child,
                        state = state,
                        stateStore = stateStore,
                        onAction = onAction,
                        pluginMap = pluginMap,
                        showUnknownPlaceholders = showUnknownPlaceholders,
                    )
                }
            }
        is RowNode ->
            Row(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .padding(node.padding.toDp()),
                horizontalArrangement = Arrangement.spacedBy(node.spacing.toDp()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                node.children.forEach { child ->
                    val childModifier = if (child is BadgeNode || child is SpacerNode) Modifier else Modifier.weight(1f)
                    RenderSduiNode(
                        node = child,
                        state = state,
                        stateStore = stateStore,
                        onAction = onAction,
                        pluginMap = pluginMap,
                        showUnknownPlaceholders = showUnknownPlaceholders,
                        modifier = childModifier,
                    )
                }
            }
        is CardNode ->
            AppCard(
                modifier = modifier,
                variant = node.variant.toCardVariant(),
                onClick = node.onClick?.let { action -> { onAction(action) } },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                    node.children.forEach { child ->
                        RenderSduiNode(
                            node = child,
                            state = state,
                            stateStore = stateStore,
                            onAction = onAction,
                            pluginMap = pluginMap,
                            showUnknownPlaceholders = showUnknownPlaceholders,
                        )
                    }
                }
            }
        is TextNode ->
            Text(
                text = stateStore.resolveTemplate(node.text, state),
                style = node.style.toComposeStyle(),
                color = node.tone.toComposeColor(),
                fontWeight =
                    if (node.style == SduiTextStyle.TitleLarge ||
                        node.style == SduiTextStyle.TitleMedium
                    ) {
                        FontWeight.Bold
                    } else {
                        null
                    },
                modifier = modifier,
            )
        is BadgeNode ->
            StatusBadge(
                text = stateStore.resolveTemplate(node.text, state),
                variant = node.variant.toStatusVariant(),
                showDot = node.showDot,
                modifier = modifier,
            )
        is ButtonNode -> RenderSduiButton(node = node, state = state, stateStore = stateStore, onAction = onAction, modifier = modifier)
        is InputNode -> RenderSduiInput(node = node, state = state, stateStore = stateStore, modifier = modifier)
        is ToggleNode -> RenderSduiToggle(node = node, state = state, stateStore = stateStore, modifier = modifier)
        is SpacerNode -> Spacer(modifier = modifier.height(node.size.toDp()))
        is DividerNode -> AppDivider(modifier = modifier)
        is ShimmerNode -> ShimmerBox(modifier = modifier.fillMaxWidth().height(node.heightDp.dp))
        is SduiUnknownNode -> {
            if (showUnknownPlaceholders) {
                StatusBadge(
                    text = "Skipped unknown SDUI node (forward-compatible fallback)",
                    variant = StatusVariant.Warning,
                    modifier = modifier,
                )
            }
        }
        else -> {
            val plugin = pluginMap[node::class]
            if (plugin != null) {
                val context =
                    SduiRenderContext(
                        state = state,
                        stateStore = stateStore,
                        onAction = onAction,
                        resolveText = { raw -> stateStore.resolveTemplate(raw, state) },
                        renderChild = { child ->
                            RenderSduiNode(
                                node = child,
                                state = state,
                                stateStore = stateStore,
                                onAction = onAction,
                                pluginMap = pluginMap,
                                showUnknownPlaceholders = showUnknownPlaceholders,
                            )
                        },
                    )
                plugin.Render(node = node, context = context)
            } else if (showUnknownPlaceholders) {
                StatusBadge(
                    text = "Unregistered SDUI widget: ${node::class.simpleName}",
                    variant = StatusVariant.Warning,
                    modifier = modifier,
                )
            }
        }
    }
}

@Composable
private fun RenderSduiButton(
    node: ButtonNode,
    state: Map<String, String>,
    stateStore: SduiStateStore,
    onAction: (SduiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stateStore.resolveTemplate(node.text, state)
    val enabled = stateStore.evaluate(node.enabledWhen, state)
    val fillModifier = modifier.fillMaxWidth()

    when (node.variant) {
        SduiButtonVariant.Primary ->
            PrimaryButton(
                text = label,
                enabled = enabled,
                onClick = { onAction(node.action) },
                modifier = fillModifier,
            )
        SduiButtonVariant.Secondary ->
            SecondaryButton(
                text = label,
                enabled = enabled,
                onClick = { onAction(node.action) },
                modifier = fillModifier,
            )
        SduiButtonVariant.Outlined ->
            AppOutlinedButton(
                text = label,
                enabled = enabled,
                onClick = { onAction(node.action) },
                modifier = fillModifier,
            )
    }
}

@Composable
private fun RenderSduiInput(
    node: InputNode,
    state: Map<String, String>,
    stateStore: SduiStateStore,
    modifier: Modifier = Modifier,
) {
    val value = state[node.stateKey].orEmpty()
    val errorMsg =
        when {
            node.isRequired && value.isEmpty() -> null
            node.minLength != null && value.isNotEmpty() && value.length < node.minLength ->
                "Minimum ${node.minLength} characters required"
            else -> null
        }

    AppTextField(
        value = value,
        onValueChange = { updated -> stateStore.update(node.stateKey, updated) },
        label = node.label,
        placeholder = node.placeholder,
        isError = errorMsg != null,
        errorMessage = errorMsg,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun RenderSduiToggle(
    node: ToggleNode,
    state: Map<String, String>,
    stateStore: SduiStateStore,
    modifier: Modifier = Modifier,
) {
    val checked = state[node.stateKey]?.toBooleanStrictOrNull() ?: node.defaultValue
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stateStore.resolveTemplate(node.label, state),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = { isChecked -> stateStore.update(node.stateKey, isChecked.toString()) },
        )
    }
}

@Composable
private fun SduiSpacing.toDp(): Dp {
    val spacing = MaterialTheme.spacing
    return when (this) {
        SduiSpacing.None -> spacing.none
        SduiSpacing.ExtraSmall -> spacing.extraSmall
        SduiSpacing.Small -> spacing.small
        SduiSpacing.Medium -> spacing.medium
        SduiSpacing.Large -> spacing.large
    }
}

@Composable
private fun SduiTextStyle.toComposeStyle(): TextStyle =
    when (this) {
        SduiTextStyle.TitleLarge -> MaterialTheme.typography.titleLarge
        SduiTextStyle.TitleMedium -> MaterialTheme.typography.titleMedium
        SduiTextStyle.BodyMedium -> MaterialTheme.typography.bodyMedium
        SduiTextStyle.BodySmall -> MaterialTheme.typography.bodySmall
        SduiTextStyle.LabelLarge -> MaterialTheme.typography.labelLarge
        SduiTextStyle.LabelMedium -> MaterialTheme.typography.labelMedium
    }

@Composable
private fun SduiTextTone.toComposeColor(): Color =
    when (this) {
        SduiTextTone.Default -> MaterialTheme.colorScheme.onSurface
        SduiTextTone.Muted -> MaterialTheme.colorScheme.onSurfaceVariant
        SduiTextTone.Primary -> MaterialTheme.colorScheme.primary
        SduiTextTone.Error -> MaterialTheme.colorScheme.error
    }

private fun SduiCardVariant.toCardVariant(): CardVariant =
    when (this) {
        SduiCardVariant.Elevated -> CardVariant.Elevated
        SduiCardVariant.Outlined -> CardVariant.Outlined
        SduiCardVariant.Filled -> CardVariant.Filled
    }

private fun SduiBadgeVariant.toStatusVariant(): StatusVariant =
    when (this) {
        SduiBadgeVariant.Success -> StatusVariant.Success
        SduiBadgeVariant.Warning -> StatusVariant.Warning
        SduiBadgeVariant.Error -> StatusVariant.Error
        SduiBadgeVariant.Info -> StatusVariant.Info
        SduiBadgeVariant.Neutral -> StatusVariant.Neutral
    }
