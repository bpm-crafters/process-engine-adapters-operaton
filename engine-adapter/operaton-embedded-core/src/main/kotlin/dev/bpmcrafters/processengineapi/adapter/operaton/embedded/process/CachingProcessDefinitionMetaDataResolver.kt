package dev.bpmcrafters.processengineapi.adapter.operaton.embedded.process

import org.operaton.bpm.engine.RepositoryService
import org.operaton.bpm.engine.repository.ProcessDefinition

/**
 * Simple in-memory caching resolver for process definition for a given process definition id.
 */
data class CachingProcessDefinitionMetaDataResolver(
  val repositoryService: RepositoryService,
  private val keys: MutableMap<String, String> = mutableMapOf(),
  private val versionTags: MutableMap<String, String?> = mutableMapOf()
) : ProcessDefinitionMetaDataResolver {

  /**
   * Resolves process definition key from repository service and uses an in-mem cache.
   * @param processDefinitionId process definition id.
   * @return corresponding key.
   */
  override fun getProcessDefinitionKey(processDefinitionId: String?): String? {
    return if (processDefinitionId == null) {
      null
    } else {
      return keys.getOrPut(processDefinitionId) {
        findProcessDefinition(processDefinitionId).key
      }
    }
  }

  /**
   * Resolves process definition version tag from repository service and uses an in-mem cache.
   * @param processDefinitionId process definition id.
   * @return corresponding version tag.
   */
  override fun getProcessDefinitionVersionTag(processDefinitionId: String?): String? {
    return if (processDefinitionId == null) {
      null
    } else {
      return versionTags.getOrPut(processDefinitionId) {
        findProcessDefinition(processDefinitionId).versionTag
      }
    }
  }

  private fun findProcessDefinition(processDefinitionId: String): ProcessDefinition =
    checkNotNull(
      repositoryService
        .createProcessDefinitionQuery()
        .processDefinitionId(processDefinitionId)
        .singleResult()
    ) { "Process definition '$processDefinitionId' not found." }
}
