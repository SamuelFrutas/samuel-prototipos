# Arquitetura — equipe coordenada pelo ChatGPT

## 1. Decisão de arquitetura

A equipe de sete funções será coordenada pelo próprio ChatGPT durante esta conversa. Não haverá integração com Groq, Gemini, OpenAI API ou outro provedor externo nesta etapa. Não precisamos pagar por chamadas de API para desenvolver a calculadora aqui.

É importante distinguir:
- Equipe de trabalho nesta conversa: o ChatGPT assume cada papel, executa as tarefas com as ferramentas disponíveis e registra decisões e evidências.
- Agentes autônomos em software: seriam processos que chamam modelos por API e continuam executando fora da conversa. Isso não faz parte do escopo atual.

Os sete papéis não são sete modelos independentes, não trabalham em segundo plano e não continuam executando quando a conversa termina. São responsabilidades especializadas aplicadas pelo ChatGPT, com revisões separadas por etapa.

## 2. Os sete papéis

1. Gerente de Projeto: recebe o objetivo, divide em tarefas, define ordem, dependências e critérios de aceite.
2. Arquiteto: escolhe a solução mais simples, define estrutura e registra decisões técnicas.
3. Front-end: implementa HTML, CSS e JavaScript da calculadora.
4. Back-end: avalia se existe necessidade real de servidor, API ou persistência. Não cria backend sem justificativa aprovada.
5. Testador: executa testes independentes e apresenta resultados e falhas reproduzíveis.
6. Revisor de Código: inspeciona código, segurança, acessibilidade, manutenção e possíveis regressões.
7. Juiz/Auditor: confronta a entrega com os critérios e evidências; aprova ou reprova com justificativa e encaminha correções.

## 3. Fluxo de trabalho

1. Gerente planeja e define critérios verificáveis.
2. Arquiteto valida ou corrige o plano.
3. Back-end avalia a necessidade de serviços; a decisão inicial é manter a calculadora estática.
4. Front-end implementa em branch isolada.
5. Testador executa verificações.
6. Revisor faz análise independente.
7. Juiz decide com base nas evidências.
8. Se houver reprovação, o Gerente abre tarefas de correção e o ciclo é repetido.
9. A entrega aprovada é apresentada ao usuário em Pull Request.
10. O usuário decide separadamente sobre merge e publicação.

O ChatGPT pode usar ferramentas de programação e GitHub disponíveis nesta conversa, mas deve relatar o que realmente executou e não afirmar que testes passaram sem executá-los.

## 4. Produtos separados

- Calculadora: aplicação estática HTML/CSS/JavaScript, executada no navegador. Não precisa de backend para as operações básicas.
- Ferramentas de apoio: o TypeScript existente é um protótipo de contratos, estados e fluxo simulado. Não é obrigatório para desenvolver a calculadora nem chama modelos reais.

Não vamos construir uma plataforma autônoma de agentes só para conseguir desenvolver este protótipo. Isso adicionaria complexidade e custo sem benefício necessário.

## 5. Escopo da calculadora

Operações: adição, subtração, multiplicação e divisão. Também deve oferecer limpar, apagar último dígito, decimais, sinal negativo e tratamento de divisão por zero.

A interface é responsiva, acessível por teclado e utilizável em celular e desktop. A lógica matemática é testada independentemente da interface. O interpretador matemático é próprio e não usa `eval`.

### Evidências de validação

- 9 testes unitários aprovados com Vitest.
- 18 verificações Playwright aprovadas em Chromium desktop e emulação móvel (9 cenários em cada projeto).
- Checagem TypeScript aprovada.
- Auditoria de dependências aprovada: zero vulnerabilidades reportadas.
- A conferência visual em um aparelho físico permanece como aceite manual do usuário.

## 6. Governança e segurança

- Trabalhar em branch isolada.
- Preservar os outros projetos e arquivos do repositório.
- Nunca gravar segredos ou chaves no código.
- Não fazer merge na main sem autorização explícita.
- Não publicar ou fazer deploy sem autorização explícita separada.
- O Juiz pode reprovar qualquer entrega sem evidências suficientes.
- O usuário mantém a decisão final.

## 7. Futuro

Somente se o usuário pedir execução autônoma fora do ChatGPT, avaliar uma plataforma de agentes com modelo/API, ferramentas restritas, persistência, limites e controles de custo. Essa decisão não deve ser antecipada nem presumida.
