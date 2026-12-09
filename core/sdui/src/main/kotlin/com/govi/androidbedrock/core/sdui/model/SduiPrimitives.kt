package com.govi.androidbedrock.core.sdui.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("column")
data class ColumnNode(
    val children: List<SduiNode> = emptyList(),
    val spacing: SduiSpacing = SduiSpacing.Small,
    val padding: SduiSpacing = SduiSpacing.None,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("row")
data class RowNode(
    val children: List<SduiNode> = emptyList(),
    val spacing: SduiSpacing = SduiSpacing.Small,
    val padding: SduiSpacing = SduiSpacing.None,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("card")
data class CardNode(
    val variant: SduiCardVariant = SduiCardVariant.Outlined,
    val children: List<SduiNode> = emptyList(),
    val onClick: SduiAction? = null,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("text")
data class TextNode(
    val text: String,
    val style: SduiTextStyle = SduiTextStyle.BodyMedium,
    val tone: SduiTextTone = SduiTextTone.Default,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("badge")
data class BadgeNode(
    val text: String,
    val variant: SduiBadgeVariant = SduiBadgeVariant.Info,
    val showDot: Boolean = true,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("button")
data class ButtonNode(
    val text: String,
    val variant: SduiButtonVariant = SduiButtonVariant.Primary,
    val action: SduiAction,
    val enabledWhen: SduiCondition? = null,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("input")
data class InputNode(
    val stateKey: String,
    val label: String? = null,
    val placeholder: String? = null,
    val isRequired: Boolean = false,
    val minLength: Int? = null,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("toggle")
data class ToggleNode(
    val stateKey: String,
    val label: String,
    val defaultValue: Boolean = false,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("spacer")
data class SpacerNode(
    val size: SduiSpacing = SduiSpacing.Medium,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("divider")
data class DividerNode(
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

@Serializable
@SerialName("shimmer")
data class ShimmerNode(
    val heightDp: Int = 72,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

/**
 * Forward-compatible fallback node used when the server sends a component type
 * that this app version does not recognize.
 */
@Serializable
data object SduiUnknownNode : SduiNode
