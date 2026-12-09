package com.govi.androidbedrock.feature.demo.presentation.sdui

import androidx.compose.runtime.Composable
import com.govi.androidbedrock.core.navigation.route.AppRoute
import com.govi.androidbedrock.core.sdui.model.SduiBadgeVariant
import com.govi.androidbedrock.core.sdui.model.SduiCondition
import com.govi.androidbedrock.core.sdui.model.SduiNode
import com.govi.androidbedrock.core.sdui.plugin.SduiNodePlugin
import com.govi.androidbedrock.core.sdui.plugin.SduiRenderContext
import com.govi.androidbedrock.core.sdui.plugin.SduiRouteResolver
import com.govi.androidbedrock.feature.demo.presentation.ui.MetricTilePluginContent
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass
import javax.inject.Inject
import kotlin.reflect.KClass

/**
 * Domain-specific SDUI widget owned by `:feature:demo` (not `:core:sdui`),
 * proving how any feature can extend the SDUI engine via Hilt multibinding.
 */
@Serializable
@SerialName("metric_tile")
data class MetricTileNode(
    val label: String,
    val value: String,
    val badge: String? = null,
    val badgeVariant: SduiBadgeVariant = SduiBadgeVariant.Success,
    override val visibleWhen: SduiCondition? = null,
) : SduiNode

class DemoMetricTilePlugin @Inject constructor() : SduiNodePlugin {
    override val nodeClass: KClass<out SduiNode> = MetricTileNode::class

    override fun registerSerializer(builder: PolymorphicModuleBuilder<SduiNode>) {
        builder.subclass(MetricTileNode::class)
    }

    @Composable
    override fun Render(
        node: SduiNode,
        context: SduiRenderContext,
    ) {
        val tile = node as? MetricTileNode ?: return
        MetricTilePluginContent(tile = tile, context = context)
    }
}

class DemoSduiRouteResolver @Inject constructor() : SduiRouteResolver {
    override fun resolve(
        target: String,
        args: Map<String, String>,
    ): AppRoute? =
        when (target) {
            "demo_hub" -> AppRoute.Demo
            "demo_detail" -> args["optionId"]?.takeIf { it.isNotBlank() }?.let { AppRoute.DemoDetail(it) }
            "home" -> AppRoute.Home
            else -> null
        }
}
