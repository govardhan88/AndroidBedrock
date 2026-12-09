package com.govi.androidbedrock.core.sdui.plugin

import androidx.compose.runtime.Composable
import com.govi.androidbedrock.core.navigation.route.AppRoute
import com.govi.androidbedrock.core.sdui.model.SduiAction
import com.govi.androidbedrock.core.sdui.model.SduiNode
import com.govi.androidbedrock.core.sdui.state.SduiStateStore
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlin.reflect.KClass

/**
 * Context passed to custom [SduiNodePlugin] renderers.
 */
data class SduiRenderContext(
    val state: Map<String, String>,
    val stateStore: SduiStateStore,
    val onAction: (SduiAction) -> Unit,
    val resolveText: (String) -> String,
    val renderChild: @Composable (SduiNode) -> Unit,
)

/**
 * Context passed to custom [SduiActionHandler] plugins.
 */
data class SduiActionContext(
    val stateStore: SduiStateStore,
    val emitMessage: suspend (String) -> Unit,
)

/**
 * Plugin contract allowing any `:feature:*` module to register custom domain widgets
 * into `:core:sdui` via Hilt `@IntoSet` multibinding.
 */
interface SduiNodePlugin {
    val nodeClass: KClass<out SduiNode>

    fun registerSerializer(builder: PolymorphicModuleBuilder<SduiNode>)

    @Composable
    fun Render(
        node: SduiNode,
        context: SduiRenderContext,
    )
}

/**
 * Plugin contract allowing any `:feature:*` module to handle custom domain actions
 * triggered from SDUI payloads.
 */
interface SduiActionHandler {
    fun registerSerializer(builder: PolymorphicModuleBuilder<SduiAction>) = Unit

    fun canHandle(action: SduiAction): Boolean

    suspend fun handle(
        action: SduiAction,
        context: SduiActionContext,
    )
}

/**
 * Resolves logical SDUI navigation targets (e.g. `"demo_detail"`) to type-safe [AppRoute]s.
 */
interface SduiRouteResolver {
    fun resolve(
        target: String,
        args: Map<String, String>,
    ): AppRoute?
}
