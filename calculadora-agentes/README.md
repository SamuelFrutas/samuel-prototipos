# Calculadora com Agentes

Projeto experimental para validar uma equipe de sete agentes de IA que planeja, implementa, testa, revisa e audita uma calculadora web simples.

## Objetivo

Construir uma calculadora funcional e, principalmente, um orquestrador reutilizável que coordene agentes especializados com autonomia controlada.

## Estado atual

- [x] Planejamento inicial aprovado pelo usuário.
- [x] Branch de trabalho criada: `setup/calculadora-agentes-architecture`.
- [ ] Arquitetura e regras de governança documentadas.
- [ ] Orquestrador implementado.
- [ ] Agentes implementados e integrados.
- [ ] Calculadora desenvolvida pelos agentes.
- [ ] Testes e auditoria concluídos.

## Estrutura planejada

- `orquestrador/`: ciclo de execução, fila de tarefas, estado e integração com GitHub.
- `agentes/`: instruções, contratos e responsabilidades dos sete agentes.
- `calculadora/`: aplicação web independente.
- `tarefas/`: especificações e critérios de aceite.
- `testes/`: testes automatizados e cenários de validação.
- `docs/`: decisões técnicas, segurança e operação.

## Princípios

1. Autonomia para planejar, programar, testar e corrigir dentro dos limites definidos.
2. Nenhum agente pode publicar em produção, fazer deploy ou integrar alterações à branch principal.
3. Toda mudança deve passar por testes, revisão e auditoria.
4. O Juiz pode reprovar e devolver tarefas, com limite de tentativas.
5. Segredos nunca podem ser gravados no repositório ou exibidos nos logs.
6. Cada execução deve registrar decisões, alterações, testes, custos e motivo de aprovação/reprovação.

Consulte [ARCHITECTURE.md](./ARCHITECTURE.md), [ROADMAP.md](./ROADMAP.md) e [GOVERNANCE.md](./GOVERNANCE.md).
