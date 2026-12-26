# Plano de execução

## Fase 0 — Preparação
- [x] Criar branch de trabalho isolada.
- [ ] Registrar arquitetura, governança e roadmap.
- [ ] Definir estrutura inicial de pastas e convenções.
- [ ] Confirmar estratégia de execução e segredos.

## Fase 1 — Fundação do orquestrador
- [ ] Inicializar Node.js + TypeScript.
- [ ] Criar configuração validada e variáveis de ambiente.
- [ ] Definir contratos Zod para tarefas, mensagens e entregas.
- [ ] Implementar máquina de estados e persistência inicial.
- [ ] Implementar logs, timeout, cancelamento e limites de execução.
- [ ] Criar testes unitários do núcleo.

## Fase 2 — Agentes e coordenação
- [ ] Implementar adaptador de provedor de IA.
- [ ] Criar instruções e contratos para os sete agentes.
- [ ] Implementar delegação, contexto e histórico.
- [ ] Implementar revisão cruzada e Juiz.
- [ ] Implementar ciclos limitados de correção.
- [ ] Criar testes com provedor simulado, sem custo de API.

## Fase 3 — Ferramentas de desenvolvimento seguras
- [ ] Criar workspace isolado por execução.
- [ ] Definir allowlist de ferramentas e comandos.
- [ ] Implementar leitura e alteração de arquivos com validação de caminhos.
- [ ] Criar integração GitHub com permissões mínimas.
- [ ] Garantir branch exclusiva e bloqueio de escrita em main.
- [ ] Preparar Pull Request sem merge automático.

## Fase 4 — Calculadora desenvolvida pelos agentes
- [ ] Gerente e Arquiteto definem especificação final.
- [ ] Front-end implementa interface e comportamento.
- [ ] Back-end documenta por que não é necessário servidor.
- [ ] Testador cria testes unitários e de navegador.
- [ ] Revisor analisa alterações.
- [ ] Juiz aprova ou devolve para correção.

## Fase 5 — Validação do laboratório
- [ ] Simular falhas intencionais e verificar recuperação.
- [ ] Verificar limites de custo, tentativas e timeout.
- [ ] Verificar isolamento e proteção de segredos.
- [ ] Confirmar que nenhum agente consegue integrar ou publicar.
- [ ] Gerar relatório final com evidências.

## Fase 6 — Revisão humana
- [ ] Abrir Pull Request para revisão do usuário.
- [ ] Aguardar autorização explícita para merge.
- [ ] Publicação somente após autorização separada.

## Critério de conclusão

O MVP estará concluído quando a equipe conseguir receber uma tarefa, planejar, produzir uma calculadora funcional, executar testes, revisar, corrigir falhas limitadas, justificar a decisão do Juiz e preparar uma entrega auditável sem realizar publicação ou merge automático.
