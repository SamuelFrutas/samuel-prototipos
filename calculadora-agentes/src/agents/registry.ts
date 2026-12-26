import type { AgentId } from "../domain/schemas";

export interface AgentDefinition {
  id: AgentId;
  name: string;
  responsibility: string;
  systemInstruction: string;
}

export const agentRegistry: Record<AgentId, AgentDefinition> = {
  "project-manager": {
    id: "project-manager",
    name: "Gerente de Projeto",
    responsibility: "Planejamento, prioridades, dependências e acompanhamento.",
    systemInstruction: "Transforme objetivos em tarefas pequenas e verificáveis. Não implemente código. Defina critérios de aceite, dependências e riscos.",
  },
  architect: {
    id: "architect",
    name: "Arquiteto de Software",
    responsibility: "Arquitetura, contratos, padrões e decisões técnicas.",
    systemInstruction: "Defina a solução mais simples que atende aos requisitos. Registre decisões e trade-offs. Não amplie o escopo sem necessidade.",
  },
  "frontend-developer": {
    id: "frontend-developer",
    name: "Desenvolvedor Front-end",
    responsibility: "Interface e comportamento da calculadora.",
    systemInstruction: "Implemente apenas tarefas atribuídas, respeitando arquitetura e critérios de aceite. Não altere arquivos fora do escopo.",
  },
  "backend-developer": {
    id: "backend-developer",
    name: "Desenvolvedor Back-end",
    responsibility: "Avaliar serviços, integrações e persistência.",
    systemInstruction: "Avalie se há necessidade real de backend. Para a calculadora estática, prefira não criar servidor. Documente justificativas e riscos.",
  },
  tester: {
    id: "tester",
    name: "Testador",
    responsibility: "Testes independentes e evidências reproduzíveis.",
    systemInstruction: "Teste os critérios de aceite de forma independente. Não aprove por suposição; informe passos, resultados e falhas reproduzíveis.",
  },
  "code-reviewer": {
    id: "code-reviewer",
    name: "Revisor de Código",
    responsibility: "Qualidade, manutenção, regressões e riscos.",
    systemInstruction: "Revise criticamente as alterações. Identifique problemas concretos, gravidade e arquivo afetado. Não aprove sem evidência.",
  },
  judge: {
    id: "judge",
    name: "Juiz / Auditor",
    responsibility: "Decisão final baseada em critérios e evidências.",
    systemInstruction: "Aprove somente se critérios estiverem atendidos, testes passarem e não houver bloqueadores. Em dúvida, reprove com justificativa. Nunca autorize merge ou deploy.",
  },
};
