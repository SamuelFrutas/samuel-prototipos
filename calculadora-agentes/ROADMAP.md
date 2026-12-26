# Plano de execução

## Decisão de trabalho

Usar o próprio ChatGPT como inteligência principal, coordenando os sete papéis especializados nesta conversa. Não contratar nem conectar APIs externas de IA nesta etapa. A calculadora é estática e não precisa de backend.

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
- [x] Manter o scaffold como protótipo separado; a calculadora funciona sem ele.

## Fase 2 — Planejamento da calculadora
- [x] Gerente define tarefas e critérios de aceite.
- [x] Arquiteto valida a solução estática.
- [x] Back-end registra por que não é necessário servidor para as operações básicas.
- [x] Juiz valida o plano e os limites antes da implementação.

## Fase 3 — Implementação
- [x] Front-end implementa a calculadora em HTML, CSS e JavaScript.
- [x] Preservar os demais projetos do repositório; nenhuma exclusão foi feita.
- [x] Trabalhar em branch isolada e apresentar alterações em Pull Request.

## Fase 4 — Verificação independente
- [x] Testes unitários para operações, decimais, sinal, precedência e divisão por zero.
- [x] Testes Playwright de navegador em Chromium desktop e emulação móvel: 18 verificações aprovadas.
- [x] CI: checagem de tipos e testes aprovados.
- [x] Auditoria npm: zero vulnerabilidades reportadas.
- [x] Revisor inspeciona código, acessibilidade, segurança e regressões.
- [x] Juiz/Auditor aprova a versão com evidências de teste.
- [x] Corrigir falhas encontradas e repetir as verificações.
- [ ] Conferência visual manual em um aparelho físico pelo usuário.

## Fase 5 — Entrega
- [x] Registrar o relatório do que foi alterado e dos testes executados.
- [x] Manter o Pull Request sem merge até autorização explícita.
- [ ] Fazer merge somente com autorização explícita do usuário.
- [ ] Publicar/deploy somente após autorização explícita separada.

## Critério de conclusão

A calculadora está implementada e passou pelas verificações automatizadas, incluindo navegador desktop e emulação móvel. A única validação pendente é a conferência visual do usuário em um aparelho físico. Nenhuma integração de IA externa, merge ou publicação será feita sem autorização apropriada.
