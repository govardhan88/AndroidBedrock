package com.govi.androidbedrock.core.navigation.route

import kotlinx.serialization.Serializable

/**
 * Type-Safe Navigation Contract for application destinations.
 *
 * Open marker interface allowing feature modules to define internal `@Serializable`
 * routes locally while keeping shared entry destinations here.
 */
interface AppRoute {
    @Serializable
    data object Home : AppRoute
}
