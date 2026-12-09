package com.govi.androidbedrock.core.sdui.model

import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable

/**
 * Open polymorphic contract for any Server-Driven UI component node.
 *
 * Feature modules can implement this interface and register custom renderers
 * via Hilt multibinding without modifying `:core:sdui`.
 */
@Polymorphic
interface SduiNode {
    val visibleWhen: SduiCondition?
        get() = null
}

/**
 * Open polymorphic contract for any Server-Driven UI interaction action.
 */
@Polymorphic
interface SduiAction

/**
 * Top-level SDUI screen payload returned by a backend API, Remote Config, or local fallback asset.
 */
@Serializable
data class SduiScreenSchema(
    val schemaVersion: Int = 1,
    val screenId: String = "sdui_screen",
    val title: String? = null,
    val initialState: Map<String, String> = emptyMap(),
    val root: SduiNode,
)

/**
 * JSON-driven condition evaluated against [com.govi.androidbedrock.core.sdui.state.SduiStateStore].
 */
@Serializable
data class SduiCondition(
    val stateKey: String,
    val equals: String? = null,
    val notEquals: String? = null,
    val isNotBlank: Boolean? = null,
)

@Serializable
enum class SduiSpacing {
    None,
    ExtraSmall,
    Small,
    Medium,
    Large,
}

@Serializable
enum class SduiTextStyle {
    TitleLarge,
    TitleMedium,
    BodyMedium,
    BodySmall,
    LabelLarge,
    LabelMedium,
}

@Serializable
enum class SduiTextTone {
    Default,
    Muted,
    Primary,
    Error,
}

@Serializable
enum class SduiButtonVariant {
    Primary,
    Secondary,
    Outlined,
}

@Serializable
enum class SduiCardVariant {
    Elevated,
    Outlined,
    Filled,
}

@Serializable
enum class SduiBadgeVariant {
    Success,
    Warning,
    Error,
    Info,
    Neutral,
}
