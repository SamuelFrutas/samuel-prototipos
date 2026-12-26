import { Orchestrator } from "./core/orchestrator";
import { MockProvider } from "./providers/mock-provider";

async function main() {
  const orchestrator = new Orchestrator(new MockProvider(), {
    maxCorrectionCycles: 2,
    maxAgentCalls: 20,
    dryRun: true,
  });

  const report = await orchestrator.execute({
    id: "calculator-mvp-001",
    title: "Planejar calculadora simples",
    objective: "Criar uma calculadora web com adição, subtração, multiplicação e divisão.",
    acceptanceCriteria: [
      "As quatro operações básicas funcionam.",
      "Divisão por zero apresenta mensagem clara.",
      "Interface utilizável em celular e desktop.",
      "A lógica matemática pode ser testada independentemente da interface.",
    ],
  });

  process.stdout.write(JSON.stringify(report, null, 2) + "\n");
  if (report.status !== "approved") process.exitCode = 1;
}

main().catch((error: unknown) => {
  process.stderr.write((error instanceof Error ? error.message : "Erro inesperado") + "\n");
  process.exitCode = 1;
});
