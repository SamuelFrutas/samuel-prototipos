# Calculadora com Equipe de Agentes

Projeto para desenvolver uma calculadora web simples com sete funções especializadas, coordenadas pelo próprio ChatGPT durante o trabalho.

## Decisão principal

Não vamos contratar nem conectar APIs de IA externas nesta etapa. O ChatGPT será a inteligência usada nesta conversa para planejar, programar, testar, revisar e auditar o projeto.

Isso é uma equipe de trabalho por funções, não sete modelos independentes executando em segundo plano. Os papéis não ficam ativos sozinhos quando a conversa termina. Se no futuro quisermos execução autônoma fora do ChatGPT, reavaliaremos essa necessidade separadamente.

## Os sete papéis

1. Gerente de Projeto: divide o objetivo em tarefas e acompanha o plano.
2. Arquiteto: define a solução técnica e verifica se ela é simples e adequada.
3. Front-end: implementa a interface e o comportamento da calculadora.
4. Back-end: avalia integrações e serviços; para esta calculadora, deve justificar qualquer proposta de backend.
5. Testador: verifica o funcionamento e registra falhas reproduzíveis.
6. Revisor de Código: procura erros, regressões e problemas de manutenção.
7. Juiz/Auditor: avalia as evidências, aprova ou reprova e exige correções.

## Estado atual

- [x] Estrutura inicial em branch isolada.
- [x] Documentação inicial e governança.
- [x] Projeto Node.js + TypeScript de apoio.
- [x] Contratos e fluxo simulado dos sete papéis.
- [x] Testes iniciais e CI.
- [ ] Ajustar o scaffold para deixar explícito que ele não precisa chamar APIs externas.
- [x] Implementar calculadora web responsiva em HTML, CSS e JavaScript.
- [x] Adicionar testes automatizados do motor matemático.
- [x] CI aprovada: typecheck e testes automatizados passaram.
- [x] Revisão de código e auditoria estática concluídas.
- [ ] Validação manual em navegador e dispositivos reais.

O código de orquestração existente é apenas um protótipo de fluxo e testes. Não representa sete IAs reais nem é necessário para o ChatGPT coordenar o trabalho nesta conversa.

## Regra de segurança

Todo trabalho no GitHub permanece em branch isolada e em Pull Request. Não fazer merge na main nem publicar/deploy sem autorização explícita do usuário. Nunca colocar chaves ou segredos no repositório.

## Abrir a calculadora

Abra `web/index.html` no navegador. A aplicação é estática e não precisa de servidor, instalação de dependências ou chave de API. Suporta mouse/toque e teclado, operações básicas, prioridade matemática, decimais, sinal negativo, apagar e divisão por zero.

## Estrutura

- src/agents/: definição dos papéis.
- src/core/: protótipo de fluxo.
- src/domain/: contratos.
- src/providers/: provedor simulado usado somente nos testes.
- tests/: testes automatizados.
- ARCHITECTURE.md: decisões técnicas.
- GOVERNANCE.md: limites e aprovações.
- ROADMAP.md: etapas do trabalho.
