package com.govi.androidbedrock.feature.demo.presentation.di

import com.govi.androidbedrock.core.navigation.FeatureEntry
import com.govi.androidbedrock.core.sdui.plugin.SduiNodePlugin
import com.govi.androidbedrock.core.sdui.plugin.SduiRouteResolver
import com.govi.androidbedrock.feature.demo.presentation.navigation.DemoFeatureEntryImpl
import com.govi.androidbedrock.feature.demo.presentation.sdui.DemoMetricTilePlugin
import com.govi.androidbedrock.feature.demo.presentation.sdui.DemoSduiRouteResolver
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class DemoNavigationModule {
    @Binds
    @IntoSet
    abstract fun bindDemoFeatureEntry(entry: DemoFeatureEntryImpl): FeatureEntry

    @Binds
    @IntoSet
    abstract fun bindDemoMetricTilePlugin(plugin: DemoMetricTilePlugin): SduiNodePlugin

    @Binds
    @IntoSet
    abstract fun bindDemoSduiRouteResolver(resolver: DemoSduiRouteResolver): SduiRouteResolver
}
