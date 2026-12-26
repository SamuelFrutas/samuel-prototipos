import { randomUUID } from "node:crypto";
import { agentRegistry } from "../agents/registry";
import {
  AgentResponseSchema,
  RunConfigSchema,
  TaskSchema,
  type AgentId,
  type AgentResponse,
  type RunConfig,
  type Task,
} from "../domain/schemas";
import { transitionTask } from "./state-machine";
import type { ModelProvider } from "../providers/provider";

export interface RunEvent {
  at: string;
  agent: AgentId | "orchestrator";
  message: string;
}

export interface RunReport {
  runId: string;
  status: "approved" | "rework" | "blocked";
  task: Task;
  responses: Partial<Record<AgentId, AgentResponse>>;
  events: RunEvent[];
}

export class Orchestrator {
  constructor(
    private readonly provider: ModelProvider,
    private readonly config: RunConfig = RunConfigSchema.parse({}),
  ) {}

  async execute(input: Omit<Task, "status" | "attempts">): Promise<RunReport> {
    const task = TaskSchema.parse({ ...input, status: "pending", attempts: 0 });
    const runId = randomUUID();
    const responses: Partial<Record<AgentId, AgentResponse>> = {};
    const events: RunEvent[] = [];
    let calls = 0;

    const log = (agent: RunEvent["agent"], message: string) => {
      events.push({ at: new Date().toISOString(), agent, message });
    };

    const invoke = async (id: AgentId, correctionFeedback?: string) => {
      if (calls >= this.config.maxAgentCalls) throw new Error("Limite de chamadas de agentes atingido.");
      calls += 1;
      log(id, "Execução iniciada.");
      const raw = await this.provider.runAgent(agentRegistry[id], {
        runId, task, previousResponses: { ...responses }, correctionFeedback,
      });
      const parsed = AgentResponseSchema.parse(raw);
      responses[id] = parsed;
      log(id, parsed.summary);
      return parsed;
    };

    try {
      let status = transitionTask(task.status, "planned");
      status = transitionTask(status, "in_progress");
      await invoke("project-manager");
      await invoke("architect");
      await invoke("backend-developer");

      let feedback: string | undefined;
      for (let cycle = 0; cycle <= this.config.maxCorrectionCycles; cycle += 1) {
        task.attempts = cycle + 1;
        await invoke("frontend-developer", feedback);
        status = transitionTask(status, "testing");
        const test = await invoke("tester");
        status = transitionTask(status, "review");
        const review = await invoke("code-reviewer");
        status = transitionTask(status, "judge");
        const judge = await invoke("judge");

        const testsPassed = test.tests.length > 0 && test.tests.every((item) => item.passed);
        const hasBlockers = review.findings.some((item) => item.severity === "blocking");
        if (judge.approved === true && testsPassed && !hasBlockers) {
          task.status = transitionTask(status, "approved");
          log("orchestrator", "Tarefa aprovada. Nenhuma integração ou publicação foi executada.");
          return { runId, status: "approved", task, responses, events };
        }

        feedback = [
          judge.summary,
          ...judge.findings.map((finding) => finding.message),
          ...test.findings.map((finding) => finding.message),
          ...review.findings.map((finding) => finding.message),
          ...(testsPassed ? [] : ["Os testes obrigatórios não passaram ou não apresentaram evidências."]),
        ].join("\n");

        if (cycle < this.config.maxCorrectionCycles) {
          status = transitionTask(status, "rework");
          status = transitionTask(status, "in_progress");
          log("orchestrator", `Entrega devolvida para correção. Ciclo ${cycle + 1}.`);
          continue;
        }

        task.status = transitionTask(status, "blocked");
        log("orchestrator", "Limite de correções atingido; intervenção humana necessária.");
        return { runId, status: "blocked", task, responses, events };
      }

      task.status = "blocked";
      return { runId, status: "blocked", task, responses, events };
    } catch (error) {
      task.status = "blocked";
      log("orchestrator", error instanceof Error ? error.message : "Falha desconhecida.");
      return { runId, status: "blocked", task, responses, events };
    }
  }
}
