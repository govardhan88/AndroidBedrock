package com.govi.androidbedrock.core.sdui.state

import com.govi.androidbedrock.core.sdui.model.SduiCondition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * Reactive key-value store backing SDUI forms, toggles, conditional visibility,
 * and `{key}` template interpolation.
 */
class SduiStateStore @Inject constructor() {
    private val _state = MutableStateFlow<Map<String, String>>(emptyMap())
    val state: StateFlow<Map<String, String>> = _state.asStateFlow()

    val current: Map<String, String>
        get() = _state.value

    fun reset(initialState: Map<String, String> = emptyMap()) {
        _state.value = initialState
    }

    fun update(
        key: String,
        value: String,
    ) {
        _state.update { it + (key to value) }
    }

    fun toggle(key: String) {
        _state.update { map ->
            val next = !(map[key]?.toBooleanStrictOrNull() ?: false)
            map + (key to next.toString())
        }
    }

    fun get(key: String): String? = _state.value[key]

    fun evaluate(
        condition: SduiCondition?,
        snapshot: Map<String, String> = _state.value,
    ): Boolean {
        if (condition == null) return true
        val actual = snapshot[condition.stateKey].orEmpty()
        val matchesEquals = condition.equals == null || actual == condition.equals
        val matchesNotEquals = condition.notEquals == null || actual != condition.notEquals
        val matchesNotBlank =
            when (condition.isNotBlank) {
                true -> actual.isNotBlank()
                false -> actual.isBlank()
                null -> true
            }
        return matchesEquals && matchesNotEquals && matchesNotBlank
    }

    fun resolveTemplate(
        template: String,
        snapshot: Map<String, String> = _state.value,
    ): String {
        if ('{' !in template) return template
        return TEMPLATE_REGEX.replace(template) { match ->
            val key = match.groupValues[1]
            snapshot[key] ?: match.value
        }
    }

    companion object {
        private val TEMPLATE_REGEX = """\{([a-zA-Z0-9_.-]+)\}""".toRegex()
    }
}
