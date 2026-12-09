package com.govi.androidbedrock.core.sdui.action

import com.govi.androidbedrock.core.sdui.model.SduiAction
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("navigate")
data class NavigateAction(
    val target: String,
    val args: Map<String, String> = emptyMap(),
) : SduiAction

@Serializable
@SerialName("navigate_back")
data object NavigateBackAction : SduiAction

@Serializable
@SerialName("track_analytics")
data class TrackAnalyticsAction(
    val eventName: String,
    val params: Map<String, String> = emptyMap(),
) : SduiAction

@Serializable
@SerialName("set_state")
data class SetStateAction(
    val key: String,
    val value: String,
) : SduiAction

@Serializable
@SerialName("toggle_state")
data class ToggleStateAction(
    val key: String,
) : SduiAction

@Serializable
@SerialName("show_message")
data class ShowMessageAction(
    val message: String,
) : SduiAction

@Serializable
@SerialName("batch")
data class BatchAction(
    val actions: List<SduiAction> = emptyList(),
) : SduiAction

/**
 * Forward-compatible fallback action used when the server sends an unrecognized action type.
 */
@Serializable
data object SduiUnknownAction : SduiAction
