package dev.bpmcrafters.processengineapi.adapter.operaton.embedded.shared

/**
 * Operaton declares variable values as non-null, but supports null values at runtime.
 */
@Suppress("UNCHECKED_CAST")
internal fun Map<String, Any?>.asEngineVariables(): Map<String, Any> = this as Map<String, Any>

/**
 * Operaton declares some optional arguments as non-null, but treats null as absent at runtime.
 */
@Suppress("UNCHECKED_CAST")
internal fun <T> T?.asOptionalEngineArgument(): T = this as T
