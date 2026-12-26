# Arquitetura inicial

## 1. Visão geral

O projeto tem dois produtos separados:

- **Calculadora:** aplicação estática executada no navegador, sem backend próprio.
- **Plataforma multiagente:** aplicação Node.js + TypeScript que coordena modelos de IA, ferramentas de desenvolvimento, testes e auditorias.

A calculadora não depende do orquestrador para funcionar. O orquestrador é uma ferramenta de desenvolvimento e operação.

## 2. Componentes

### Orquestrador

Responsável por:
- receber um objetivo e convertê-lo em tarefas verificáveis;
- manter estado e histórico de execução;
- selecionar o agente responsável por cada etapa;
- fornecer contexto e ferramentas com permissões mínimas;
- controlar orçamento, tentativas, tempo limite e cancelamento;
- validar saídas estruturadas;
- coordenar correções e produzir relatório final.

### Adaptador de modelos

Interface independente do fornecedor de IA. Deve permitir trocar o provedor/modelo por configuração, sem alterar a lógica dos agentes. Chaves e endpoints privados são carregados exclusivamente do ambiente.

### Agentes

1. **Gerente de Projeto:** transforma objetivos em tarefas, define dependências e acompanha progresso.
2. **Arquiteto:** define componentes, contratos, padrões e decisões técnicas.
3. **Front-end:** implementa a interface da calculadora.
4. **Back-end:** avalia necessidades de serviços, integrações e persistência; não cria backend sem justificativa aprovada pelo Arquiteto.
5. **Testador:** cria e executa testes independentes e relata falhas reproduzíveis.
6. **Revisor de Código:** analisa legibilidade, manutenção, regressões e riscos.
7. **Juiz/Auditor:** avalia evidências e critérios de aceite; aprova, reprova ou devolve com justificativa.

### Integração GitHub

- Todo trabalho ocorre em branch isolada.
- Alterações são aplicadas em workspace temporário e verificadas antes de commit.
- O orquestrador pode abrir Pull Request após aprovação do Juiz.
- Não há merge automático, deploy ou escrita na branch principal.
- O token do GitHub deve ter somente permissões necessárias.

## 3. Fluxo de execução

1. Entrada do objetivo.
2. Gerente cria plano, tarefas, dependências e critérios de aceite.
3. Arquiteto revisa o plano e registra decisões.
4. Gerente libera tarefas para os agentes de implementação.
5. Agente implementador trabalha em branch isolada.
6. Testador executa verificações automatizadas e testes funcionais.
7. Revisor realiza análise independente.
8. Juiz avalia código, testes, revisão, critérios e riscos.
9. Em caso de reprovação, gera tarefas de correção e retorna ao agente responsável.
10. Ao atingir limite de tentativas ou orçamento, interrompe e solicita intervenção.
11. Quando aprovado, prepara Pull Request para revisão humana.
12. O usuário decide se integra e publica.

## 4. Estado das tarefas

Estados iniciais:
`pending`, `planned`, `in_progress`, `testing`, `review`, `judge`, `rework`, `approved`, `blocked`, `cancelled`.

Toda transição deve registrar data, agente, motivo e evidências. Estados finais não podem ser alterados sem nova execução ou reabertura explícita.

## 5. Contratos entre agentes

As respostas dos agentes devem seguir schemas validados, não texto livre como única fonte de controle. Cada entrega deve incluir:
- resumo;
- arquivos afetados;
- decisões e premissas;
- testes executados e resultados;
- riscos ou limitações;
- próxima ação recomendada.

O orquestrador valida os schemas e nunca executa comandos arbitrários sugeridos em texto livre.

## 6. Stack proposta

- Node.js LTS + TypeScript.
- Zod para validação de entradas e saídas.
- Vitest para testes unitários do orquestrador e da calculadora.
- Playwright para testes de navegador.
- GitHub Actions para execução sob demanda no MVP.
- GitHub Pull Requests para revisão humana.
- HTML, CSS e JavaScript para a calculadora.

Dependências definitivas serão confirmadas na implementação, após verificar versões atuais e compatibilidade.

## 7. Persistência e execução

O primeiro MVP deve manter o estado em arquivos JSON versionáveis como artefatos de execução, sem adicionar banco de dados prematuramente. A arquitetura deve isolar a camada de persistência para permitir SQLite ou banco gerenciado caso execuções longas e concorrentes exijam isso.

GitHub Actions será acionado manualmente no início. Não haverá execução contínua ou agendada até que limites de custo, cancelamento e segurança estejam comprovados.

## 8. Observabilidade

Cada execução terá identificador único e log estruturado contendo:
- tarefa e agente;
- modelo/provedor utilizado;
- duração e tentativas;
- tokens/custo estimado, quando disponível;
- arquivos alterados;
- resultados dos testes;
- decisão do Juiz e justificativa.

Nunca registrar chaves, tokens, dados privados ou conteúdo sensível desnecessário.

## 9. Escopo funcional da calculadora

Operações básicas: adição, subtração, multiplicação e divisão. Também deverá oferecer limpar, apagar último dígito, números decimais, sinal negativo e tratamento de divisão por zero.

A interface será responsiva, acessível por teclado e utilizável em celular e desktop. O comportamento matemático será testado independentemente da interface.

## 10. Fora do escopo inicial

- Backend de produção para a calculadora.
- Banco de dados remoto.
- Agentes com acesso irrestrito ao repositório ou à infraestrutura.
- Merge ou deploy automático.
- Treinamento de modelo próprio.
- Execução permanente em servidor.
