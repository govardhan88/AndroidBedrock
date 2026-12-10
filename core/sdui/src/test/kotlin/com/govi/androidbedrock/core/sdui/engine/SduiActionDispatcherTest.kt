package com.govi.androidbedrock.core.sdui.engine

import com.govi.androidbedrock.core.firebase.analytics.AnalyticsTracker
import com.govi.androidbedrock.core.navigation.AppNavigator
import com.govi.androidbedrock.core.navigation.NavigationIntent
import com.govi.androidbedrock.core.navigation.route.AppRoute
import com.govi.androidbedrock.core.sdui.action.BatchAction
import com.govi.androidbedrock.core.sdui.action.NavigateAction
import com.govi.androidbedrock.core.sdui.action.NavigateBackAction
import com.govi.androidbedrock.core.sdui.action.SduiUnknownAction
import com.govi.androidbedrock.core.sdui.action.SetStateAction
import com.govi.androidbedrock.core.sdui.action.ShowMessageAction
import com.govi.androidbedrock.core.sdui.action.ToggleStateAction
import com.govi.androidbedrock.core.sdui.action.TrackAnalyticsAction
import com.govi.androidbedrock.core.sdui.model.SduiAction
import com.govi.androidbedrock.core.sdui.plugin.SduiActionContext
import com.govi.androidbedrock.core.sdui.plugin.SduiActionHandler
import com.govi.androidbedrock.core.sdui.plugin.SduiRouteResolver
import com.govi.androidbedrock.core.sdui.state.SduiStateStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SduiActionDispatcherTest {
    private lateinit var navigator: FakeNavigator
    private lateinit var analyticsTracker: FakeAnalyticsTracker
    private lateinit var stateStore: SduiStateStore

    private class FakeNavigator : AppNavigator {
        override val navigationChannel: Flow<NavigationIntent> = emptyFlow()
        var lastRoute: Any? = null
        var backCalled = false

        override fun navigateTo(
            route: Any,
            popUpToRoute: Any?,
            inclusive: Boolean,
            isSingleTop: Boolean,
        ) {
            lastRoute = route
        }

        override fun navigateBack() {
            backCalled = true
        }

        override fun popTo(
            route: Any,
            inclusive: Boolean,
        ) = Unit
    }

    private class FakeAnalyticsTracker : AnalyticsTracker {
        val events = mutableListOf<Pair<String, Map<String, Any?>>>()

        override fun logEvent(
            name: String,
            params: Map<String, Any?>,
        ) {
            events.add(name to params)
        }

        override fun setUserProperty(
            name: String,
            value: String?,
        ) = Unit

        override fun setUserId(userId: String?) = Unit

        override fun resetAnalyticsData() = Unit
    }

    private data class CustomSyncAction(
        val id: String,
    ) : SduiAction

    private data object UnhandledCustomAction : SduiAction

    private data class TestDetailRoute(
        val optionId: String,
    ) : AppRoute

    @Before
    fun setUp() {
        navigator = FakeNavigator()
        analyticsTracker = FakeAnalyticsTracker()
        stateStore = SduiStateStore()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `dispatch executes batch, state updates, interpolation, analytics, and message events`() =
        runTest {
            stateStore.reset(mapOf("user" to "Govardhan"))
            val dispatcher =
                SduiActionDispatcher(
                    appNavigator = navigator,
                    analyticsTracker = analyticsTracker,
                    actionHandlers = emptySet(),
                    routeResolvers = emptySet(),
                )
            val collectedEvents = mutableListOf<SduiUiEvent>()
            val job =
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                    dispatcher.events.collect { collectedEvents.add(it) }
                }

            dispatcher.dispatch(
                BatchAction(
                    actions =
                        listOf(
                            SetStateAction("role", "Lead for {user}"),
                            ToggleStateAction("accepted"),
                            TrackAnalyticsAction("sdui_tap", mapOf("user" to "{user}")),
                            ShowMessageAction("Done for {user}"),
                        ),
                ),
                stateStore,
            )

            assertEquals("Lead for Govardhan", stateStore.get("role"))
            assertEquals("true", stateStore.get("accepted"))
            assertEquals("sdui_tap", analyticsTracker.events.single().first)
            assertEquals("Govardhan", analyticsTracker.events.single().second["user"])
            assertEquals(
                SduiUiEvent.ShowMessage("Done for Govardhan"),
                collectedEvents.firstOrNull { e -> e is SduiUiEvent.ShowMessage },
            )
            job.cancel()
        }

    @Test
    fun `dispatch resolves registered routes and warns on unresolved routes`() =
        runTest {
            stateStore.reset(mapOf("opt" to "sdui-engine"))
            val resolver =
                object : SduiRouteResolver {
                    override fun resolve(
                        target: String,
                        args: Map<String, String>,
                    ): AppRoute? =
                        if (target == "demo_detail") {
                            TestDetailRoute(args["optionId"].orEmpty())
                        } else {
                            null
                        }
                }
            val dispatcher =
                SduiActionDispatcher(
                    appNavigator = navigator,
                    analyticsTracker = analyticsTracker,
                    actionHandlers = emptySet(),
                    routeResolvers = setOf(resolver),
                )

            dispatcher.dispatch(
                NavigateAction(target = "demo_detail", args = mapOf("optionId" to "{opt}")),
                stateStore,
            )
            assertEquals(TestDetailRoute("sdui-engine"), navigator.lastRoute)

            dispatcher.dispatch(NavigateAction(target = "missing_screen"), stateStore)
            val firstEvent = dispatcher.events.first()
            assertTrue(firstEvent is SduiUiEvent.ActionExecuted || firstEvent is SduiUiEvent.ShowMessage)

            dispatcher.dispatch(NavigateBackAction, stateStore)
            assertTrue(navigator.backCalled)
        }

    @Test
    fun `dispatch delegates custom action to matching handler and skips unknown actions`() =
        runTest {
            var handledId: String? = null
            val handler =
                object : SduiActionHandler {
                    override fun canHandle(action: SduiAction): Boolean = action is CustomSyncAction

                    override suspend fun handle(
                        action: SduiAction,
                        context: SduiActionContext,
                    ) {
                        handledId = (action as CustomSyncAction).id
                        context.emitMessage("Synced $handledId")
                    }
                }
            val dispatcher =
                SduiActionDispatcher(
                    appNavigator = navigator,
                    analyticsTracker = analyticsTracker,
                    actionHandlers = setOf(handler),
                    routeResolvers = emptySet(),
                )

            dispatcher.dispatch(CustomSyncAction("order_7"), stateStore)
            assertEquals("order_7", handledId)
            assertEquals(SduiUiEvent.ShowMessage("Synced order_7"), dispatcher.events.first())

            dispatcher.dispatch(SduiUnknownAction, stateStore)
            assertEquals(SduiUiEvent.ActionExecuted("ignored_unknown_action"), dispatcher.events.first())

            dispatcher.dispatch(UnhandledCustomAction, stateStore)
            assertEquals(
                SduiUiEvent.ActionExecuted("unhandled_action(UnhandledCustomAction)"),
                dispatcher.events.first(),
            )
        }
}
