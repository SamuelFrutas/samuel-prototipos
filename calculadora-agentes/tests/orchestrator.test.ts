import { describe, expect, it } from "vitest";
import { Orchestrator } from "../src/core/orchestrator";
import { MockProvider } from "../src/providers/mock-provider";

describe("orchestrator", () => {
  it("executa os sete papéis no modo simulado", async () => {
    const orchestrator = new Orchestrator(new MockProvider());
    const report = await orchestrator.execute({
      id: "test-001",
      title: "Teste de fluxo",
      objective: "Validar o encadeamento dos agentes.",
      acceptanceCriteria: ["O fluxo simulado deve terminar aprovado."],
    });

    expect(report.status).toBe("approved");
    expect(report.task.status).toBe("approved");
    expect(Object.keys(report.responses)).toHaveLength(7);
    expect(report.events.length).toBeGreaterThan(0);
  });

  it("não aprova se os testes falharem", async () => {
    const provider = new MockProvider();
    const failingProvider = {
      runAgent: async (agent: Parameters<typeof provider.runAgent>[0], context: Parameters<typeof provider.runAgent>[1]) => {
        const result = await provider.runAgent(agent, context);
        if (agent.id === "tester") {
          return { ...result, tests: [{ name: "falha simulada", passed: false }] };
        }
        return result;
      },
    };
    const orchestrator = new Orchestrator(failingProvider, {
      maxCorrectionCycles: 0,
      maxAgentCalls: 12,
      dryRun: true,
    });
    const report = await orchestrator.execute({
      id: "test-002",
      title: "Teste de reprovação",
      objective: "Garantir que falhas não sejam aprovadas.",
      acceptanceCriteria: ["Teste falho deve bloquear a entrega."],
    });

    expect(report.status).toBe("blocked");
    expect(report.task.status).toBe("blocked");
  });
});
