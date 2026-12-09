package com.govi.androidbedrock.core.sdui.di

import com.govi.androidbedrock.core.sdui.plugin.SduiActionHandler
import com.govi.androidbedrock.core.sdui.plugin.SduiNodePlugin
import com.govi.androidbedrock.core.sdui.plugin.SduiRouteResolver
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

@Module
@InstallIn(SingletonComponent::class)
abstract class SduiModule {
    @Multibinds
    abstract fun bindNodePlugins(): Set<SduiNodePlugin>

    @Multibinds
    abstract fun bindActionHandlers(): Set<SduiActionHandler>

    @Multibinds
    abstract fun bindRouteResolvers(): Set<SduiRouteResolver>
}
