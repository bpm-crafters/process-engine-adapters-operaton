package dev.bpmcrafters.processengineapi.adapter.operaton.embedded.shared

import dev.bpmcrafters.processengineapi.adapter.operaton.embedded.process.CachingProcessDefinitionMetaDataResolver
import dev.bpmcrafters.processengineapi.adapter.operaton.embedded.process.StartProcessApiImpl
import dev.bpmcrafters.processengineapi.adapter.operaton.embedded.task.completion.OperatonUserTaskCompletionApiImpl
import dev.bpmcrafters.processengineapi.adapter.operaton.embedded.task.modification.OperatonUserTaskModificationApiImpl
import dev.bpmcrafters.processengineapi.impl.task.SubscriptionRepository
import dev.bpmcrafters.processengineapi.process.StartProcessByDefinitionCmd
import dev.bpmcrafters.processengineapi.task.ChangePayloadModifyTaskCmd.UpdatePayloadTaskCmd
import dev.bpmcrafters.processengineapi.task.CompleteTaskByErrorCmd
import dev.bpmcrafters.processengineapi.task.CompleteTaskCmd
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.operaton.bpm.engine.ProcessEngine
import org.operaton.bpm.engine.impl.cfg.StandaloneInMemProcessEngineConfiguration
import org.operaton.bpm.engine.task.Task
import org.operaton.bpm.model.bpmn.Bpmn

private const val PROCESS_KEY = "null-arguments"
private const val ERROR_CODE = "REJECTED"

internal class NullEngineArgumentsITest {

  private val commandExecutor = EngineCommandExecutor { it.run() }
  private lateinit var engine: ProcessEngine
  private lateinit var instanceId: String

  @BeforeEach
  fun `start process with null variable`() {
    engine = StandaloneInMemProcessEngineConfiguration().apply {
      processEngineName = PROCESS_KEY
      jdbcUrl = "jdbc:h2:mem:$PROCESS_KEY"
      isJobExecutorActivate = false
    }.buildProcessEngine()
    engine.repositoryService.createDeployment().addModelInstance("$PROCESS_KEY.bpmn", processModel()).deploy()
    instanceId = StartProcessApiImpl(
      runtimeService = engine.runtimeService,
      repositoryService = engine.repositoryService,
      commandExecutor = commandExecutor,
      processDefinitionMetaDataResolver = CachingProcessDefinitionMetaDataResolver(engine.repositoryService),
    ).startProcess(StartProcessByDefinitionCmd(PROCESS_KEY, { mapOf("started" to null) })).get().instanceId
  }

  @AfterEach
  fun `close engine`() = engine.close()

  @Test
  fun `should keep null variable on process start`() {
    assertThat(processVariables()).containsEntry("started", null)
  }

  @Test
  fun `should keep null variable on task completion`() {
    completionApi().completeTask(CompleteTaskCmd(currentTask().id) { mapOf("completed" to null) }).get()

    assertThat(processVariables()).containsEntry("completed", null)
  }

  @Test
  fun `should keep null variable on task payload update`() {
    OperatonUserTaskModificationApiImpl(engine.taskService, commandExecutor)
      .update(UpdatePayloadTaskCmd(currentTask().id, mapOf("updated" to null))).get()

    assertThat(engine.taskService.getVariablesLocal(currentTask().id)).containsEntry("updated", null)
  }

  @Test
  fun `should throw bpmn error without message and keep null variable`() {
    completionApi().completeTaskByError(
      CompleteTaskByErrorCmd(currentTask().id, ERROR_CODE, null) { mapOf("failed" to null) }
    ).get()

    assertThat(currentTask().taskDefinitionKey).isEqualTo("handle-error")
    assertThat(processVariables()).containsEntry("failed", null).containsEntry("errorMessage", null)
  }

  private fun completionApi() =
    OperatonUserTaskCompletionApiImpl(engine.taskService, mock<SubscriptionRepository>(), commandExecutor)

  private fun currentTask(): Task = checkNotNull(engine.taskService.createTaskQuery().singleResult())

  private fun processVariables(): Map<String, Any?> = engine.runtimeService.getVariables(instanceId)

  private fun processModel() = Bpmn.createExecutableProcess(PROCESS_KEY)
    .operatonHistoryTimeToLive(1)
    .startEvent()
    .userTask("work")
    .userTask("follow-up")
    .endEvent()
    .moveToActivity("work")
    .boundaryEvent()
    .errorEventDefinition().error(ERROR_CODE).errorMessageVariable("errorMessage").errorEventDefinitionDone()
    .userTask("handle-error")
    .endEvent()
    .done()
}
