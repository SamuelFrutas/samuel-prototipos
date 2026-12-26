import type { AgentId, AgentResponse } from "../domain/schemas";
import type { AgentContext, ModelProvider } from "./provider";
import type { AgentDefinition } from "../agents/registry";

export class MockProvider implements ModelProvider {
  async runAgent(agent: AgentDefinition, context: AgentContext): Promise<AgentResponse> {
    const outputs: Record<AgentId, AgentResponse> = {
      "project-manager": {
        summary: "Plano criado para uma calculadora web simples.",
        decisions: ["Separar interface e lógica matemática.", "Manter o escopo sem backend."],
        filesChanged: [], tests: [], findings: [],
      },
      architect: {
        summary: "Arquitetura estática aprovada para a calculadora.",
        decisions: ["HTML, CSS e JavaScript no navegador.", "Testar a lógica matemática isoladamente."],
        filesChanged: [], tests: [], findings: [],
      },
      "frontend-developer": {
        summary: "Implementação simulada concluída; nenhuma alteração real foi feita pelo provedor de demonstração.",
        decisions: ["A execução atual é apenas um teste do fluxo."],
        filesChanged: [], tests: [], findings: [],
      },
      "backend-developer": {
        summary: "Backend não é necessário para as operações locais da calculadora.",
        decisions: ["Não criar servidor nem banco de dados."],
        filesChanged: [], tests: [], findings: [],
      },
      tester: {
        summary: "Execução simulada dos critérios de teste.",
        decisions: [], filesChanged: [],
        tests: [{ name: "Fluxo de demonstração", passed: true, details: "O provedor simulado respondeu corretamente." }],
        findings: [],
      },
      "code-reviewer": {
        summary: "Revisão simulada; não há diff real para inspecionar.",
        decisions: [], filesChanged: [], tests: [],
        findings: [{ severity: "warning", message: "A revisão real depende da integração com ferramentas de código." }],
      },
      judge: {
        summary: "Demonstração do fluxo aprovada, não representa aprovação de código de produção.",
        decisions: ["Usar esta execução apenas para validar o encadeamento do orquestrador."],
        filesChanged: [], tests: [], findings: [], approved: true,
      },
    };

    void context;
    return outputs[agent.id];
  }
}
