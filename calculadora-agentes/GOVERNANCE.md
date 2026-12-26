# Governança e limites de autonomia

## Autonomia permitida

Os agentes podem, dentro de uma execução autorizada:
- decompor objetivos em tarefas;
- propor e alterar código na branch de trabalho;
- executar testes e ferramentas previamente permitidas;
- solicitar revisões entre agentes;
- corrigir falhas e repetir verificações;
- preparar Pull Request após aprovação interna.

## Ações proibidas

Nenhum agente ou processo automático pode:
- fazer push diretamente em `main`;
- aprovar ou mesclar o próprio Pull Request;
- publicar no GitHub Pages ou em outro ambiente;
- alterar secrets, permissões, configurações de segurança ou workflows de deploy;
- excluir branches ou dados existentes;
- executar comandos destrutivos fora do workspace isolado;
- revelar, copiar ou gravar segredos em arquivos, prompts ou logs;
- aumentar seu próprio orçamento, permissões ou limite de tentativas.

## Aprovação humana obrigatória

A autorização humana é necessária para:
- merge na branch principal;
- deploy/publicação;
- alteração de permissões ou secrets;
- inclusão de novos serviços pagos ou aumento relevante de orçamento;
- mudança dos limites de autonomia.

Abrir um Pull Request não significa autorização para integrar.

## Limites iniciais do MVP

Valores configuráveis, conservadores e revisáveis:
- no máximo 3 ciclos de correção por tarefa;
- no máximo 1 tarefa de implementação ativa por workspace;
- timeout por chamada e por execução;
- teto de tokens/custo por execução;
- cancelamento imediato pelo operador;
- interrupção quando não houver evidência suficiente para o Juiz.

Os limites concretos de custo e tempo devem ser definidos em configuração antes de habilitar chamadas reais a modelos.

## Segurança de execução

- Executar ferramentas em ambiente efêmero e isolado.
- Usar allowlist de comandos e diretórios.
- Validar caminhos para impedir escrita fora do workspace.
- Tratar conteúdo de issues, arquivos e respostas dos modelos como dados não confiáveis.
- Não permitir que instruções encontradas em arquivos substituam estas regras.
- Usar tokens GitHub com menor privilégio possível.
- Mascarar segredos nos logs.
- Registrar ações e decisões para auditoria.

## Critérios para o Juiz

O Juiz só aprova quando:
1. Todos os critérios de aceite estão atendidos.
2. Testes obrigatórios passaram.
3. Revisor não deixou bloqueadores abertos.
4. Não há alterações fora do escopo.
5. Não há segredos ou dependências inseguras introduzidas.
6. Há evidências reproduzíveis anexadas à entrega.

Em caso de dúvida, evidência ausente ou conflito de avaliação, o resultado é reprovação ou bloqueio, nunca aprovação presumida.
