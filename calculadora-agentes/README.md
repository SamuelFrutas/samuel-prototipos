# Calculadora com equipe de agentes

Calculadora web simples, rápida e responsiva, desenvolvida com um fluxo de trabalho dividido em sete responsabilidades especializadas.

## Como a equipe funciona neste projeto

O próprio ChatGPT coordena os sete papéis nesta conversa:

1. **Gerente de Projeto:** divide o objetivo em tarefas e critérios de aceite.
2. **Arquiteto:** define a solução técnica mais simples.
3. **Front-end:** implementa a interface e os comportamentos.
4. **Back-end:** avalia se um servidor é realmente necessário.
5. **Testador:** executa testes independentes.
6. **Revisor de Código:** procura falhas, regressões e riscos.
7. **Juiz/Auditor:** aprova ou reprova com base em evidências e pede correções.

**Limite importante:** nesta versão, esses papéis são coordenados pelo ChatGPT. Não são sete modelos independentes, não executam em segundo plano e não continuam trabalhando quando a conversa termina. O orquestrador TypeScript no repositório é um protótipo de fluxo com provedor simulado, não uma plataforma autônoma ligada a modelos reais.

## Estado da entrega

- [x] Calculadora responsiva em HTML, CSS e JavaScript.
- [x] Soma, subtração, multiplicação e divisão.
- [x] Prioridade matemática, decimais e números negativos.
- [x] Limpar, apagar último dígito e suporte ao teclado.
- [x] Mensagem clara para divisão por zero e expressões inválidas.
- [x] 9 testes unitários aprovados.
- [x] 18 testes de navegador aprovados: Chromium desktop e emulação móvel.
- [x] Checagem TypeScript aprovada.
- [x] Auditoria de dependências: zero vulnerabilidades reportadas.
- [x] Revisão e decisão do Juiz/Auditor concluídas.
- [ ] Conferência visual manual em um aparelho físico pelo usuário.

A emulação móvel valida o layout e os cliques em uma tela de celular, mas não substitui a conferência em um aparelho real.

## Abrir a calculadora

Abra `web/index.html` diretamente no navegador. A calculadora é estática: não precisa de servidor, banco de dados, chave de API ou instalação para ser usada.

## Executar os testes

Requer Node.js 22 e npm:

```bash
cd calculadora-agentes
npm install
npm test
npx playwright install chromium
npm run test:e2e
```

No Linux, se o Playwright solicitar bibliotecas do sistema, use `npx playwright install --with-deps chromium`.

A GitHub Actions executa checagem de tipos, testes unitários, auditoria de dependências e testes de navegador em cada atualização do Pull Request.

## Estrutura

- `web/`: calculadora pronta para abrir no navegador.
- `src/agents/`: definição dos sete papéis.
- `src/core/`: protótipo da máquina de estados e orquestração.
- `src/domain/`: contratos e validações.
- `src/providers/`: provedor simulado para testes.
- `tests/`: testes unitários e de navegador.
- `ARCHITECTURE.md`: decisões técnicas.
- `GOVERNANCE.md`: limites e aprovações.
- `ROADMAP.md`: etapas e estado do trabalho.

## Segurança e publicação

O trabalho está isolado na branch `setup/calculadora-agentes-architecture` e no Pull Request #6. Nenhum outro projeto do repositório foi removido. Não foi feito merge na `main` nem deploy/publicação. Essas ações continuam dependendo de autorização explícita do usuário.
