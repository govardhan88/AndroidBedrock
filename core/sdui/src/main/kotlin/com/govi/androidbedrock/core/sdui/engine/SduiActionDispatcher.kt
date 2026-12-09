package com.govi.androidbedrock.core.sdui.engine

import com.govi.androidbedrock.core.firebase.analytics.AnalyticsTracker
import com.govi.androidbedrock.core.navigation.AppNavigator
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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

sealed interface SduiUiEvent {
    data class ShowMessage(
        val message: String,
    ) : SduiUiEvent

    data class ActionExecuted(
        val summary: String,
    ) : SduiUiEvent
}

/**
 * Executes built-in and plugin-contributed [SduiAction]s against Bedrock's
 * navigation, analytics, and local SDUI state systems.
 */
class SduiActionDispatcher @Inject constructor(
    private val appNavigator: AppNavigator,
    private val analyticsTracker: AnalyticsTracker,
    private val actionHandlers: Set<@JvmSuppressWildcards SduiActionHandler>,
    private val routeResolvers: Set<@JvmSuppressWildcards SduiRouteResolver>,
) {
    private val _events = Channel<SduiUiEvent>(Channel.BUFFERED)
    val events: Flow<SduiUiEvent> = _events.receiveAsFlow()

    suspend fun dispatch(
        action: SduiAction,
        stateStore: SduiStateStore,
    ) {
        when (action) {
            is SetStateAction -> {
                val resolved = stateStore.resolveTemplate(action.value)
                stateStore.update(action.key, resolved)
                _events.send(SduiUiEvent.ActionExecuted("set_state(${action.key}=$resolved)"))
            }
            is ToggleStateAction -> {
                stateStore.toggle(action.key)
                _events.send(
                    SduiUiEvent.ActionExecuted("toggle_state(${action.key}=${stateStore.get(action.key)})"),
                )
            }
            is ShowMessageAction -> {
                val msg = stateStore.resolveTemplate(action.message)
                _events.send(SduiUiEvent.ShowMessage(msg))
                _events.send(SduiUiEvent.ActionExecuted("show_message(\"$msg\")"))
            }
            is TrackAnalyticsAction -> {
                val resolvedParams = action.params.mapValues { (_, v) -> stateStore.resolveTemplate(v) }
                analyticsTracker.logEvent(action.eventName, resolvedParams)
                _events.send(
                    SduiUiEvent.ActionExecuted("track_analytics(${action.eventName}, $resolvedParams)"),
                )
            }
            is NavigateAction -> handleNavigate(action, stateStore)
            is NavigateBackAction -> {
                appNavigator.navigateBack()
                _events.send(SduiUiEvent.ActionExecuted("navigate_back()"))
            }
            is BatchAction -> {
                action.actions.forEach { nested -> dispatch(nested, stateStore) }
            }
            is SduiUnknownAction -> {
                _events.send(SduiUiEvent.ActionExecuted("ignored_unknown_action"))
            }
            else -> {
                val handler = actionHandlers.firstOrNull { it.canHandle(action) }
                if (handler != null) {
                    val context =
                        SduiActionContext(
                            stateStore = stateStore,
                            emitMessage = { msg -> _events.send(SduiUiEvent.ShowMessage(msg)) },
                        )
                    handler.handle(action, context)
                } else {
                    _events.send(
                        SduiUiEvent.ActionExecuted("unhandled_action(${action::class.simpleName})"),
                    )
                }
            }
        }
    }

    private suspend fun handleNavigate(
        action: NavigateAction,
        stateStore: SduiStateStore,
    ) {
        val resolvedArgs = action.args.mapValues { (_, v) -> stateStore.resolveTemplate(v) }
        val route = routeResolvers.firstNotNullOfOrNull { it.resolve(action.target, resolvedArgs) }
        if (route != null) {
            appNavigator.navigateTo(route)
            _events.send(SduiUiEvent.ActionExecuted("navigate(target=${action.target})"))
        } else {
            val msg = "No route resolver registered for SDUI target '${action.target}'."
            _events.send(SduiUiEvent.ShowMessage(msg))
            _events.send(SduiUiEvent.ActionExecuted("unresolved_route(${action.target})"))
        }
    }
}
