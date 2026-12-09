package com.govi.androidbedrock.core.sdui.parser

import com.govi.androidbedrock.core.base.result.AppError
import com.govi.androidbedrock.core.base.result.AppResult
import com.govi.androidbedrock.core.sdui.action.BatchAction
import com.govi.androidbedrock.core.sdui.action.NavigateAction
import com.govi.androidbedrock.core.sdui.action.NavigateBackAction
import com.govi.androidbedrock.core.sdui.action.SduiUnknownAction
import com.govi.androidbedrock.core.sdui.action.SetStateAction
import com.govi.androidbedrock.core.sdui.action.ShowMessageAction
import com.govi.androidbedrock.core.sdui.action.ToggleStateAction
import com.govi.androidbedrock.core.sdui.action.TrackAnalyticsAction
import com.govi.androidbedrock.core.sdui.model.BadgeNode
import com.govi.androidbedrock.core.sdui.model.ButtonNode
import com.govi.androidbedrock.core.sdui.model.CardNode
import com.govi.androidbedrock.core.sdui.model.ColumnNode
import com.govi.androidbedrock.core.sdui.model.DividerNode
import com.govi.androidbedrock.core.sdui.model.InputNode
import com.govi.androidbedrock.core.sdui.model.RowNode
import com.govi.androidbedrock.core.sdui.model.SduiAction
import com.govi.androidbedrock.core.sdui.model.SduiNode
import com.govi.androidbedrock.core.sdui.model.SduiScreenSchema
import com.govi.androidbedrock.core.sdui.model.SduiUnknownNode
import com.govi.androidbedrock.core.sdui.model.ShimmerNode
import com.govi.androidbedrock.core.sdui.model.SpacerNode
import com.govi.androidbedrock.core.sdui.model.TextNode
import com.govi.androidbedrock.core.sdui.model.ToggleNode
import com.govi.androidbedrock.core.sdui.plugin.SduiActionHandler
import com.govi.androidbedrock.core.sdui.plugin.SduiNodePlugin
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Forward-compatible polymorphic JSON parser for SDUI payloads.
 *
 * Automatically merges built-in primitives/actions with any feature-contributed
 * [SduiNodePlugin] and [SduiActionHandler] serializers. Unrecognized `"type"` entries
 * safely fall back to [SduiUnknownNode] and [SduiUnknownAction].
 */
@Singleton
class SduiParser @Inject constructor(
    nodePlugins: Set<@JvmSuppressWildcards SduiNodePlugin>,
    actionHandlers: Set<@JvmSuppressWildcards SduiActionHandler>,
) {
    constructor() : this(emptySet(), emptySet())

    constructor(nodePlugins: Set<SduiNodePlugin>) : this(nodePlugins, emptySet())

    private val serializersModule =
        SerializersModule {
            polymorphic(SduiNode::class) {
                subclass(ColumnNode::class)
                subclass(RowNode::class)
                subclass(CardNode::class)
                subclass(TextNode::class)
                subclass(BadgeNode::class)
                subclass(ButtonNode::class)
                subclass(InputNode::class)
                subclass(ToggleNode::class)
                subclass(SpacerNode::class)
                subclass(DividerNode::class)
                subclass(ShimmerNode::class)
                subclass(SduiUnknownNode::class)
                nodePlugins.forEach { it.registerSerializer(this) }
                defaultDeserializer { SduiUnknownNode.serializer() }
            }
            polymorphic(SduiAction::class) {
                subclass(NavigateAction::class)
                subclass(NavigateBackAction::class)
                subclass(TrackAnalyticsAction::class)
                subclass(SetStateAction::class)
                subclass(ToggleStateAction::class)
                subclass(ShowMessageAction::class)
                subclass(BatchAction::class)
                subclass(SduiUnknownAction::class)
                actionHandlers.forEach { it.registerSerializer(this) }
                defaultDeserializer { SduiUnknownAction.serializer() }
            }
        }

    val json: Json =
        Json {
            classDiscriminator = "type"
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
            encodeDefaults = false
            serializersModule = this@SduiParser.serializersModule
        }

    fun parseScreen(rawJson: String): AppResult<SduiScreenSchema> {
        if (rawJson.isBlank()) {
            return AppResult.Error(
                AppError.Validation(message = "SDUI JSON payload cannot be empty."),
            )
        }
        return try {
            AppResult.Success(json.decodeFromString<SduiScreenSchema>(rawJson))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppResult.Error(
                AppError.Validation(
                    message = e.message ?: "Failed to parse SDUI schema JSON.",
                    cause = e,
                ),
            )
        }
    }

    fun encodeScreen(schema: SduiScreenSchema): String = json.encodeToString(SduiScreenSchema.serializer(), schema)
}
