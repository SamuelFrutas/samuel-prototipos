# Calculadora com Agentes

Laboratório para construir uma calculadora web simples usando uma equipe de sete agentes especializados e um orquestrador reutilizável.

## Estado atual

- [x] Documentação inicial de arquitetura e governança.
- [x] Branch isolada `setup/calculadora-agentes-architecture`.
- [x] Projeto Node.js + TypeScript inicializado.
- [x] Contratos Zod para tarefas e respostas dos agentes.
- [x] Registro dos sete papéis especializados.
- [x] Máquina de estados e fluxo inicial de coordenação.
- [x] Provedor simulado para testar sem chave de API ou custo.
- [x] Testes unitários iniciais.
- [x] Workflow de CI para checagem de tipos e testes.
- [ ] Adaptador de modelo real.
- [ ] Ferramentas de código em workspace isolado.
- [ ] Persistência e cancelamento de execuções.
- [ ] Calculadora implementada e validada pelos agentes.

## Estrutura

- `src/agents/`: papéis e instruções dos agentes.
- `src/core/`: orquestração e máquina de estados.
- `src/domain/`: schemas e contratos.
- `src/providers/`: adaptadores de modelos (atualmente, somente mock).
- `tests/`: testes automatizados.
- `ARCHITECTURE.md`: desenho técnico.
- `GOVERNANCE.md`: autonomia e limites.
- `ROADMAP.md`: etapas e critérios de conclusão.

## Executar localmente

Requer Node.js 20 ou superior.

```bash
npm install
npm run typecheck
npm test
npm run dev
```

A execução atual usa `MockProvider`: ela valida o encadeamento dos sete agentes com respostas simuladas. **Ainda não chama modelos de IA, não altera arquivos com agentes e não publica nada.**

## Segurança

Os agentes não têm acesso direto ao GitHub, shell ou deploy nesta etapa. Não há merge ou publicação automática. A integração real só será adicionada com permissões mínimas, workspace isolado, limites de custo e aprovação humana para merge/deploy.
