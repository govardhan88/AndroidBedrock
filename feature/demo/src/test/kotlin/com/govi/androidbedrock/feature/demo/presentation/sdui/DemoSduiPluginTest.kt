package com.govi.androidbedrock.feature.demo.presentation.sdui

import com.govi.androidbedrock.core.base.result.AppResult
import com.govi.androidbedrock.core.navigation.route.AppRoute
import com.govi.androidbedrock.core.sdui.parser.SduiParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoSduiPluginTest {
    @Test
    fun `all DemoSduiPresets parse cleanly with DemoMetricTilePlugin registered`() {
        val parser = SduiParser(nodePlugins = setOf(DemoMetricTilePlugin()))

        DemoSduiPresets.all.forEach { preset ->
            val result = parser.parseScreen(preset.json)
            assertTrue("Preset ${preset.id} failed to parse", result is AppResult.Success)
        }
    }

    @Test
    fun `DemoSduiRouteResolver resolves known logical targets and rejects unknown ones`() {
        val resolver = DemoSduiRouteResolver()

        assertEquals(AppRoute.Demo, resolver.resolve("demo_hub", emptyMap()))
        assertEquals(AppRoute.Home, resolver.resolve("home", emptyMap()))
        assertEquals(
            AppRoute.DemoDetail("sdui-engine"),
            resolver.resolve("demo_detail", mapOf("optionId" to "sdui-engine")),
        )
        assertNull(resolver.resolve("demo_detail", emptyMap()))
        assertNull(resolver.resolve("unknown_target", emptyMap()))
    }
}
