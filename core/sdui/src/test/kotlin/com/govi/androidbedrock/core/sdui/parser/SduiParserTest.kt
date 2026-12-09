package com.govi.androidbedrock.core.sdui.parser

import androidx.compose.runtime.Composable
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
import com.govi.androidbedrock.core.sdui.model.SduiBadgeVariant
import com.govi.androidbedrock.core.sdui.model.SduiButtonVariant
import com.govi.androidbedrock.core.sdui.model.SduiCardVariant
import com.govi.androidbedrock.core.sdui.model.SduiCondition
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
import com.govi.androidbedrock.core.sdui.plugin.SduiActionContext
import com.govi.androidbedrock.core.sdui.plugin.SduiActionHandler
import com.govi.androidbedrock.core.sdui.plugin.SduiNodePlugin
import com.govi.androidbedrock.core.sdui.plugin.SduiRenderContext
import com.govi.androidbedrock.core.sdui.state.SduiStateStore
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.reflect.KClass

class SduiParserTest {
    @Serializable
    @SerialName("custom_banner")
    data class CustomBannerNode(
        val headline: String,
        override val visibleWhen: SduiCondition? = null,
    ) : SduiNode

    @Serializable
    @SerialName("custom_ping")
    data class CustomPingAction(
        val channel: String,
    ) : SduiAction

    private val customNodePlugin =
        object : SduiNodePlugin {
            override val nodeClass: KClass<out SduiNode> = CustomBannerNode::class

            override fun registerSerializer(builder: PolymorphicModuleBuilder<SduiNode>) {
                builder.subclass(CustomBannerNode::class)
            }

            @Composable
            override fun Render(
                node: SduiNode,
                context: SduiRenderContext,
            ) = Unit
        }

    private val customActionHandler =
        object : SduiActionHandler {
            override fun registerSerializer(builder: PolymorphicModuleBuilder<SduiAction>) {
                builder.subclass(CustomPingAction::class)
            }

            override fun canHandle(action: SduiAction): Boolean = action is CustomPingAction

            override suspend fun handle(
                action: SduiAction,
                context: SduiActionContext,
            ) = Unit
        }

    @Test
    fun `parseScreen returns Validation error on blank or invalid json`() {
        val parser = SduiParser()

        val blankResult = parser.parseScreen("   ")
        assertTrue(blankResult is AppResult.Error)

        val invalidResult = parser.parseScreen("{ invalid json")
        assertTrue(invalidResult is AppResult.Error)
    }

    @Test
    fun `parseScreen decodes nested primitives and forward-compatible unknown types`() {
        val parser = SduiParser()
        val raw =
            """
            {
              "schemaVersion": 3,
              "screenId": "home_feed",
              "initialState": { "tier": "VIP" },
              "root": {
                "type": "column",
                "children": [
                  { "type": "text", "text": "Welcome {tier}" },
                  { "type": "future_video_widget_v99", "autoplay": true },
                  {
                    "type": "button",
                    "text": "Tap",
                    "action": { "type": "future_action_v99", "payload": 42 }
                  }
                ]
              }
            }
            """.trimIndent()

        val result = parser.parseScreen(raw)
        assertTrue(result is AppResult.Success)
        val schema = (result as AppResult.Success).data
        assertEquals(3, schema.schemaVersion)
        assertEquals("home_feed", schema.screenId)
        val root = schema.root as ColumnNode
        assertEquals(3, root.children.size)
        assertEquals("Welcome {tier}", (root.children[0] as TextNode).text)
        assertTrue(root.children[1] is SduiUnknownNode)
        assertTrue((root.children[2] as ButtonNode).action is SduiUnknownAction)
    }

    @Test
    fun `parseScreen supports custom feature node and action plugins`() {
        val parser =
            SduiParser(
                nodePlugins = setOf(customNodePlugin),
                actionHandlers = setOf(customActionHandler),
            )
        val raw =
            """
            {
              "screenId": "plugin_screen",
              "root": {
                "type": "card",
                "children": [
                  { "type": "custom_banner", "headline": "Feature Extensible" },
                  {
                    "type": "button",
                    "text": "Ping",
                    "action": {
                      "type": "batch",
                      "actions": [
                        { "type": "custom_ping", "channel": "payments" },
                        { "type": "navigate", "target": "checkout", "args": { "id": "99" } }
                      ]
                    }
                  }
                ]
              }
            }
            """.trimIndent()

        val result = parser.parseScreen(raw)
        assertTrue(result is AppResult.Success)
        val card = (result as AppResult.Success).data.root as CardNode
        assertEquals("Feature Extensible", (card.children[0] as CustomBannerNode).headline)
        val batch = (card.children[1] as ButtonNode).action as BatchAction
        assertEquals("payments", (batch.actions[0] as CustomPingAction).channel)
        assertEquals("checkout", (batch.actions[1] as NavigateAction).target)
    }

    @Test
    fun `encodeScreen round-trips all built-in SduiNode primitives and SduiActions`() {
        val parser = SduiParser()
        val schema =
            SduiScreenSchema(
                schemaVersion = 1,
                screenId = "roundtrip",
                title = "Full Schema",
                initialState = mapOf("k" to "v"),
                root =
                    ColumnNode(
                        spacing = SduiSpacing.Medium,
                        padding = SduiSpacing.Small,
                        children =
                            listOf(
                                RowNode(
                                    spacing = SduiSpacing.Small,
                                    children =
                                        listOf(
                                            TextNode(
                                                text = "Hello",
                                                style = SduiTextStyle.TitleMedium,
                                                tone = SduiTextTone.Primary,
                                            ),
                                            BadgeNode(
                                                text = "New",
                                                variant = SduiBadgeVariant.Success,
                                                showDot = true,
                                            ),
                                        ),
                                ),
                                CardNode(
                                    variant = SduiCardVariant.Elevated,
                                    onClick = NavigateBackAction,
                                    children =
                                        listOf(
                                            InputNode(
                                                stateKey = "email",
                                                label = "Email",
                                                placeholder = "you@domain.com",
                                                isRequired = true,
                                                minLength = 5,
                                            ),
                                            ToggleNode(
                                                stateKey = "opt_in",
                                                label = "Subscribe",
                                                defaultValue = true,
                                            ),
                                            SpacerNode(size = SduiSpacing.Small),
                                            DividerNode(),
                                            ShimmerNode(heightDp = 48),
                                            ButtonNode(
                                                text = "Go",
                                                variant = SduiButtonVariant.Secondary,
                                                enabledWhen = SduiCondition(stateKey = "opt_in", equals = "true"),
                                                action =
                                                    BatchAction(
                                                        actions =
                                                            listOf(
                                                                SetStateAction("a", "b"),
                                                                ToggleStateAction("opt_in"),
                                                                ShowMessageAction("Hi"),
                                                                TrackAnalyticsAction("ev", mapOf("p" to "1")),
                                                                NavigateAction("home"),
                                                            ),
                                                    ),
                                            ),
                                        ),
                                ),
                            ),
                    ),
            )
        val encoded = parser.encodeScreen(schema)
        val decoded = parser.parseScreen(encoded)
        assertTrue(decoded is AppResult.Success)
        assertEquals(schema, (decoded as AppResult.Success).data)
    }

    @Test
    fun `plugin contexts expose stateStore and render helpers`() {
        val store = SduiStateStore()
        val context =
            SduiRenderContext(
                state = mapOf("x" to "1"),
                stateStore = store,
                onAction = {},
                resolveText = { store.resolveTemplate(it, mapOf("x" to "1")) },
                renderChild = {},
            )
        assertEquals("1", context.resolveText("{x}"))
        assertEquals(store, context.stateStore)
    }
}
