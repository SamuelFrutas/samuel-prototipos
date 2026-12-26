# Plano de execução

## Decisão de trabalho

Usar o próprio ChatGPT como inteligência principal, coordenando os sete papéis especializados nesta conversa. Não contratar nem conectar APIs externas de IA nesta etapa. Não construir um runtime autônomo desnecessário para a calculadora.

## Fase 0 — Preparação
- [x] Criar branch isolada.
- [x] Registrar arquitetura, governança e roadmap.
- [x] Definir estrutura inicial e convenções.
- [x] Definir os sete papéis e seus limites.

## Fase 1 — Organização do fluxo
- [x] Criar protótipo TypeScript com contratos e estados.
- [x] Criar fluxo simulado para testar a coordenação.
- [x] Criar testes iniciais e CI.
- [x] Registrar que o protótipo não representa agentes autônomos nem exige API externa.
- [ ] Simplificar ou manter apenas as partes do scaffold que realmente ajudarem no projeto.

## Fase 2 — Planejamento da calculadora
- [ ] Gerente define tarefas e critérios de aceite.
- [ ] Arquiteto valida a solução.
- [ ] Back-end registra por que não é necessário servidor para as operações básicas.
- [ ] Juiz valida o plano antes da implementação.

## Fase 3 — Implementação
- [x] Front-end implementa a calculadora em HTML, CSS e JavaScript.
- [ ] Preservar os demais projetos do repositório.
- [ ] Trabalhar em branch isolada e apresentar alterações em Pull Request.

## Fase 4 — Verificação independente
- [x] Criar testes automatizados para operações, decimais, sinal, precedência e divisão por zero.
- [x] CI: checagem de tipos e testes automatizados aprovados.
- [ ] Validar manualmente teclado, celular e desktop.
- [x] Revisor inspeciona código, acessibilidade, segurança e regressões.
- [x] Juiz/Auditor aprova a primeira versão com ressalva de validação manual em navegador.
- [ ] Corrigir e repetir as verificações quando necessário.

## Fase 5 — Entrega
- [ ] Apresentar relatório do que foi alterado e dos testes realmente executados.
- [ ] Manter o Pull Request sem merge até autorização explícita.
- [ ] Fazer merge somente com autorização explícita do usuário.
- [ ] Publicar/deploy somente após autorização explícita separada.

## Critério de conclusão

A calculadora deve funcionar corretamente, ser responsiva e ter testes e revisão documentados. O Juiz deve emitir uma decisão fundamentada. Nenhuma integração de IA externa, merge ou publicação será feita sem solicitação e autorização apropriadas.
