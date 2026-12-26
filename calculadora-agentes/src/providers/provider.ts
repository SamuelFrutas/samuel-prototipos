import type { AgentId, AgentResponse, Task } from "../domain/schemas";
import type { AgentDefinition } from "../agents/registry";

export interface AgentContext {
  runId: string;
  task: Task;
  previousResponses: Partial<Record<AgentId, AgentResponse>>;
  correctionFeedback?: string;
}

export interface ModelProvider {
  runAgent(
    agent: AgentDefinition,
    context: AgentContext,
  ): Promise<AgentResponse>;
}
