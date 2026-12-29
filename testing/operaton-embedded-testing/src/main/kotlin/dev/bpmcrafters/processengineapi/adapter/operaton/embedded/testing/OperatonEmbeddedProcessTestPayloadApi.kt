package dev.bpmcrafters.processengineapi.adapter.operaton.embedded.testing

import dev.bpmcrafters.processengineapi.testing.api.ProcessTestPayloadApi
import org.operaton.bpm.engine.ProcessEngine

internal class OperatonEmbeddedProcessTestPayloadApi(private val engine: ProcessEngine) : ProcessTestPayloadApi {

  // Operaton declares variable values as non-null, but supports null values at runtime
  @Suppress("UNCHECKED_CAST")
  override fun updateProcessPayload(instanceId: String, payload: Map<String, Any?>) =
    engine.runtimeService.setVariables(instanceId, payload as Map<String, Any>)

  override fun getProcessPayload(instanceId: String): Map<String, Any?> =
    engine.runtimeService.getVariables(instanceId).toMap()

  override fun getTaskPayload(taskId: String): Map<String, Any?> =
    engine.taskService.getVariablesLocal(taskId).toMap()
}
