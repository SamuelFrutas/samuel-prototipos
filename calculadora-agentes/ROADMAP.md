# Plano de execução

## Fase 0 — Preparação
- [x] Criar branch de trabalho isolada.
- [x] Registrar arquitetura, governança e roadmap.
- [x] Definir estrutura inicial de pastas e convenções.
- [x] Definir stack e regras de proteção.

## Fase 1 — Fundação do orquestrador
- [x] Inicializar Node.js + TypeScript.
- [x] Definir contratos Zod para tarefas e respostas.
- [x] Registrar os sete agentes e suas responsabilidades.
- [x] Implementar máquina de estados.
- [x] Implementar fluxo inicial de coordenação.
- [x] Criar provedor simulado para testes sem API.
- [x] Criar testes unitários iniciais.
- [x] Criar CI para checagem de tipos e testes.
- [ ] Adicionar persistência de execuções.
- [ ] Adicionar timeout, cancelamento e limites de orçamento por execução.
- [ ] Validar configuração por variáveis de ambiente.

## Fase 2 — Agentes e coordenação real
- [ ] Implementar adaptador de provedor de IA.
- [ ] Implementar delegação com contexto e histórico persistente.
- [ ] Implementar ciclos de correção com evidências.
- [ ] Implementar limites de custo e telemetria.
- [ ] Testar falhas de provedor, respostas inválidas e interrupções.

## Fase 3 — Ferramentas de desenvolvimento seguras
- [ ] Criar workspace isolado por execução.
- [ ] Definir allowlist de ferramentas e comandos.
- [ ] Implementar leitura e alteração de arquivos com validação de caminhos.
- [ ] Integrar GitHub com permissões mínimas e branch exclusiva.
- [ ] Bloquear escrita em main, merge e deploy automáticos.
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

A equipe deve receber uma tarefa, planejar, produzir uma calculadora funcional, executar testes independentes, revisar, corrigir falhas dentro dos limites, justificar a decisão do Juiz e preparar uma entrega auditável sem realizar merge ou publicação automática.
