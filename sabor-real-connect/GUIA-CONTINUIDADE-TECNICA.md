# Sabor Real Connect — Guia de continuidade técnica

> Documento de passagem para outro desenvolvedor/assistente. Leia antes de alterar o projeto.
>
> **Estado real:** o Sabor Real Connect é um protótipo front-end. Não está conectado ao WhatsApp, ao Firebase/Firestore nem à API do Samuel Frutas Bot. Os dados demonstrativos ficam no navegador (localStorage). Não confundir simulação com integração funcionando.

## 1. Repositórios e finalidade

- **Protótipo Connect:** SamuelFrutas/samuel-prototipos, branch main, arquivo sabor-real-connect/index.html.
- **Samuel Frutas Bot (referência funcional):** SamuelFrutas/SamuelFrutasbot, branch main.
- O Connect será a central de atendimento: conversas, mensagens, organização de pedidos, encomendas, configurações e operação do bot.
- O Samuel Frutas Bot é a referência existente de automação WhatsApp, regras de atendimento e painel administrativo.
- A meta é evoluir o Connect para um produto real, reutilizando e integrando corretamente as regras do Bot, sem simplesmente copiar a interface antiga.

## 2. Estado atual do Connect (protótipo)

### Tecnologia e persistência
- Aplicação de página única em HTML, CSS e JavaScript, atualmente concentrada em sabor-real-connect/index.html.
- Não existe backend do Connect.
- Não existe login real no Connect.
- Não há chamadas à API do Samuel Frutas Bot.
- Não há conexão Firebase/Firestore.
- readData() lê localStorage["sabor-connect-demo"]; persist() salva conversas, tarefas, encomendas, respostas rápidas, estado demonstrativo do WhatsApp e configurações do Bot.
- Os dados iniciais de conversas e tarefas são exemplos fixos (seed). Não são conversas reais.
- A conexão WhatsApp, QR, estado ligado/desligado do Bot e envio de anexos são simulações locais.
- Ações de mensagens e pedidos não são enviadas a clientes reais.

### Menus e páginas atuais
1. **Conversas:** lista de clientes com filtros Todas, Esperando separação e Finalizados; busca; mudança de status diretamente na lista; visualização do chat; notas internas; seleção de mensagens; envio de mensagens demonstrativas; organização de pedido; marcação de dívida e baixa de dívida.
2. **WhatsApp:** tela demonstrativa de conexão, QR ilustrativo e botões de simular conexão/desconexão. QR não é válido e não autentica uma sessão.
3. **Encomendas:** lista de encomendas agendadas criadas no protótipo.
4. **Respostas rápidas:** cadastrar, editar e excluir mensagens prontas.
5. **Ausência:** ativar/desativar e editar a mensagem.
6. **Aviso:** ativar/desativar e editar a mensagem.
7. **Horários:** criar, editar, excluir e salvar faixas de dias/horários e suas mensagens.
8. **PIX:** chave, titular e mensagem de pagamento.
9. **Responsável:** número do responsável.
10. **Bloqueios:** adicionar e remover números bloqueados.
11. **Sobre:** documentação e orientação técnica.

Há também funções auxiliares de organização de pedido por IA simulada e captura de voz do navegador; não presumir que sejam IA conectada ou transcrição garantida em todos os aparelhos.

### Funções importantes no código do Connect
- readData(): carrega o estado local.
- persist(): aplica a limpeza de mensagens antigas e grava o estado local.
- pruneOldMessages(): regra demonstrativa de retenção de 40 dias por conversa.
- conversations(), chatView(), refreshBoard(): tela de conversas e chat.
- moveConversation() / changeStatus(): movimentação de status.
- markSelectedAsDebt(), settleDebt(), hasOpenDebt(): controle demonstrativo de dívidas.
- renderMessageContent(), handleChatAttachment(), toggleAudioRecording(): renderização/anexo e gravação local de mídia.
- openOrderOrganizer(), organize(), confirmOrganizedOrder(): organização demonstrativa do pedido.
- quickSettingsPage() e funções edit/save/deleteQuickMessage(): respostas rápidas.
- absencePage(), warningPage(), schedulesPage(), pixPage(), responsiblePage(), blockedPage(): configurações.
- toggleBotPower(): muda apenas o estado local demonstrativo; não liga/desliga o processo real do Bot.
- render() mapeia a chave da página para a função que produz seu HTML.

## 3. Samuel Frutas Bot — implementação encontrada no repositório

### Stack
- Node.js com ES modules e Express 5.
- WhatsApp Web via @whiskeysockets/baileys 7.
- Firebase Admin SDK e Cloud Firestore.
- QR Code via pacote qrcode.
- Existe um módulo experimental em src/assistant.js que usa cliente compatível com OpenAI apontado para Groq (modelo padrão llama-3.3-70b-versatile). Esse módulo pertence ao Bot legado e não representa a IA definida para o Sabor Real Connect.
- Leitura de comprovante PIX com src/pixReceiptReader.js e PDF.js.
- Inicialização em src/boot.js, que importa src/server.js.

### Arquivos e responsabilidades
- src/server.js: servidor Express, inicialização Firebase, autenticação do painel, endpoints de configuração, WhatsApp e bloqueios; injeta o controle geral de ligar/desligar no painel antigo.
- src/whatsapp.js: sessão Baileys, QR, reconexão, recebimento de mensagens, regras automáticas, envio e gravação do histórico no Firestore, bloqueios e tratamento de comprovante PIX.
- src/rules.js: fuso horário America/Sao_Paulo, períodos de atendimento, horários e mensagens iniciais padrão.
- src/messageIntent.js: classificação local de intenções como PIX, lista de produtos e outras mensagens.
- src/products.js: leitura e normalização do catálogo no Firestore.
- src/assistant.js: módulo experimental de geração de resposta, catálogo e histórico recente. **Na versão examinada, não está importado/chamado por src/whatsapp.js. Não assumir que a IA responde automaticamente no fluxo atual. O uso de Groq nesse módulo legado não deve substituir nem redefinir a decisão do projeto de usar o ChatGPT incorporado ao aplicativo.**
- src/pixReceiptReader.js: identifica e analisa mídia de comprovante PIX.
- src/pedidos.js: endpoints autenticados para consultar/criar/editar/excluir produtos e consultar/alterar o estado de disponibilidade do site de pedidos.
- public/admin.html: painel administrativo antigo do Bot; suas abas são WhatsApp, Ausência, Aviso, Horários, PIX, Responsável e Bloqueios.
- package.json: dependências e comando de inicialização.

### Fluxo atual de mensagem WhatsApp
1. Baileys recebe evento messages.upsert do tipo notify.
2. Ignora grupos, status/broadcast/newsletter, mensagens enviadas pelo próprio número e números bloqueados.
3. O Bot verifica se está habilitado em config/bot.botEnabled.
4. Comprovante PIX em imagem/documento pode ser encaminhado ao leitor específico.
5. Mensagens recebidas são agrupadas por conversa por uma janela de debounce de 8 segundos.
6. O Bot consulta configurações no Firestore e estado da conversa.
7. Se ainda não respondeu naquele dia, prioriza mensagem de ausência ativa; depois aviso ativo; depois intenções especiais (PIX/lista); por fim mensagem inicial do horário, quando o tipo de mensagem aciona esse comportamento.
8. Depois da primeira resposta diária, ainda trata intenções especiais de PIX/lista, salva a mensagem do cliente e atualiza estado.
9. O envio usa Baileys e tenta salvar mensagem enviada/recebida no histórico do Firestore.
10. Há reconexão automática com espera progressiva quando a sessão cai, exceto quando a sessão é encerrada por logout.

**Limitações observadas:** o extrator identifica texto/caption de imagem, vídeo, documento e áudio, mas o fluxo de histórico examinado salva principalmente texto/caption ou marcador [mídia]; não equivale a um arquivo de mídia completo armazenado e exibido em uma caixa de entrada. Áudio pode acionar mensagem inicial, mas não foi encontrada transcrição geral de áudio neste fluxo. O leitor de comprovante PIX é um tratamento específico, não uma galeria completa de mídia.

### Regras de horário em src/rules.js
Fuso horário: America/Sao_Paulo.
- Dias úteis: antes das 08h; entregas de 08h a 13h; barraca após entregas até 17h; período após barraca até 20h; período noturno a partir das 20h.
- Sábado: antes das 08h; entregas de 08h a 14h; depois das 14h, período fechado.
- Domingo: mensagem específica de domingo.
- Menu de produtos é considerado disponível de segunda a sábado a partir das 20h ou antes das 13h.
- Mensagens podem ser configuradas em messageSchedule e initialMessages; a função de seleção considera dia da semana e intervalos que podem atravessar a meia-noite.
- O padrão de debounce do recebimento é 8.000 ms.
- Não inventar regras comerciais adicionais; confirmar com o responsável antes de alterar regras do Bot.

### Endpoints reais existentes no Samuel Frutas Bot
Todos os endpoints abaixo são do servidor do Bot, não do protótipo Connect:
- GET /health: saúde pública simples.
- GET /api/health: saúde autenticada e status WhatsApp.
- POST /api/admin/login, POST /api/admin/recover, POST /api/admin/logout: autenticação/recuperação/saída do painel.
- POST /api/whatsapp/reconnect: solicita reconexão.
- GET /api/whatsapp/status, GET /api/whatsapp/qr: estado e QR da sessão.
- GET /api/config, PUT /api/config: leitura e atualização parcial das configurações do Bot.
- GET /api/blocked-numbers, POST /api/blocked-numbers, DELETE /api/blocked-numbers/:number: lista e manutenção de bloqueios.
- GET /api/pedidos/products, POST /api/pedidos/products, PUT /api/pedidos/products/:id, DELETE /api/pedidos/products/:id: catálogo para o sistema de pedidos.
- GET /api/pedidos/config, PUT /api/pedidos/config: estado de disponibilidade do site de pedidos.

A autenticação das rotas administrativas usa token Bearer mantido em memória pelo servidor; o painel antigo guarda o token na sessionStorage. Planejar renovação/expiração e segurança adequada antes de expor uma API maior.

## 4. Estrutura de dados conhecida no Firestore do Bot

- config/bot: configurações do Bot, incluindo botEnabled, absence, warning, messageSchedule, initialMessages, pixKey, pixName, pixMessage, responsibleNumber, blockedNumbers e outras configurações.
- config/adminAuth: dados de autenticação administrativa.
- products/{productId}: catálogo de produtos e medidas/preços; produtos arquivados são filtrados pelo módulo de catálogo.
- conversations/{jidNormalizado}: estado da conversa e data de atualização.
- conversations/{jidNormalizado}/messages/{messageId}: direção, texto e timestamp de criação. O código examinado usa direction como client e bot em partes do fluxo.
- config/bot também é usado pelo sistema de pedidos para siteOffline.

Antes de criar coleções/tabelas novas, definir contrato e migração; não presumir que o Connect já tenha essas coleções.

## 5. Integração futura recomendada para o Connect

### Arquitetura
- **Frontend:** manter o Connect como interface responsiva; retirar dados seed e ações simuladas gradualmente.
- **Backend:** criar API própria para o Connect ou ampliar o servidor existente de forma organizada. Não colocar credenciais Firebase, chaves de IA ou credenciais de WhatsApp no navegador.
- **WhatsApp:** reutilizar uma única sessão/serviço Baileys já existente (ou decidir formalmente por Cloud API). Evitar duas sessões concorrentes com o mesmo número.
- **Banco:** Firestore pode ser reaproveitado, com esquema documentado para usuários, conversas, mensagens, anexos, tarefas, pedidos, notas internas, dívidas, respostas rápidas e configurações.
- **Tempo real:** usar listener Firestore ou WebSocket/SSE para atualizar mensagens e status sem recarregar a página.
- **Arquivos:** mídia recebida/enviada deve ter metadados no banco e arquivo em armazenamento próprio (por exemplo Firebase Storage); não guardar base64 grande em documento Firestore nem depender de localStorage.
- **Autorização:** autenticação de usuário, papéis/permissões e validação no servidor para cada ação.

### Contratos a implementar antes de conectar a interface
- Lista paginada de conversas, filtros por status, busca e contagem de não lidas.
- Histórico paginado de mensagens por conversa, ordenado por timestamp real.
- Envio de texto, imagem, áudio, documento e outros tipos permitidos; status de envio/erro.
- Recebimento de eventos WhatsApp e atualização em tempo real.
- Mudança de status da conversa sem abrir o chat.
- Notas internas privadas (nunca enviar ao cliente).
- Respostas rápidas administráveis.
- Organizador de pedidos: entrada da mensagem, resultado estruturado, revisão humana e confirmação explícita.
- Encomendas com data, cliente, itens, status e vínculo à conversa.
- Dívidas: vínculo estável ao ID da mensagem, valor/observação quando aplicável, estado pago/aberto e auditoria. Não usar índice de array como ID permanente.
- Bloqueios sincronizados com a coleção/configuração oficial do Bot.
- Configurações do Bot sincronizadas com /api/config ou serviço de configuração compartilhado.
- Estado do Bot sincronizado com config/bot.botEnabled; não manter um toggle local independente.
- Conexão WhatsApp usando os endpoints reais de status, QR e reconexão.

### Retenção de 40 dias
- O Connect tem uma regra demonstrativa de 40 dias em pruneOldMessages(), aplicada ao salvar no localStorage.
- O Bot Firestore examinado **não mostrou uma rotina de expurgo de 40 dias**.
- Na implementação real, gravar timestamp do servidor para cada mensagem e aplicar retenção no backend/Firestore (por job agendado/TTL ou rotina segura), por conversa, preservando apenas metadados de dívidas quando a mensagem expirar.
- Definir com clareza se o período é 40 dias corridos ou 40 datas de calendário; manter a mesma regra em todas as telas e serviços.
- A exclusão de conteúdo deve abranger anexos no Storage e referências no banco, respeitando auditoria e obrigações legais.

### Migração das configurações
Mapear as chaves atuais do Connect para as chaves do Bot:
- ausência → absence.enabled, absence.message
- aviso → warning.enabled, warning.message
- horários → messageSchedule e initialMessages
- PIX → pixKey, pixName, pixMessage
- responsável → responsibleNumber
- bloqueios → blockedNumbers via endpoints específicos
- ligar/desligar Bot → botEnabled

Não sobrescrever o documento inteiro de configuração com valores locais. Fazer atualização parcial (merge), validar os campos no backend e preservar configurações que o Connect ainda não conhece.


## 6A. Decisão de IA do projeto: ChatGPT incorporado ao aplicativo

Esta decisão é específica do projeto Sabor Real: **o assistente de IA utilizado será o ChatGPT incorporado ao aplicativo**. Não tratar Gemini nem o módulo experimental Groq de src/assistant.js como substitutos aprovados.

### Como a integração deve funcionar
1. O aplicativo/Connect reúne o contexto da conversa selecionada e os dados necessários para a tarefa.
2. O aplicativo disponibiliza ao ChatGPT as instruções do sistema, regras comerciais, catálogo e modelos de organização em contexto textual estruturado.
3. Regras e prompts que precisam ser atualizados pelo site devem ser publicados em arquivos estáticos, por exemplo TXT e JSON, com versão e data de atualização. O aplicativo pode buscar/ler esses arquivos e repassar seu conteúdo ao ChatGPT pela integração já usada no aplicativo.
4. O ChatGPT interpreta o texto e devolve uma resposta ou pedido estruturado. Ele não deve ser tratado como um mecanismo que executa JavaScript do site, acessa diretamente o Firestore ou altera o WhatsApp por conta própria.
5. O Connect recebe o resultado, apresenta uma prévia editável e exige confirmação humana antes de registrar pedido, marcar dívida ou enviar mensagem ao cliente.
6. O catálogo e os preços devem vir da fonte oficial do banco/API, nunca ser inventados pelo modelo. O contexto enviado deve conter apenas os dados necessários para aquela conversa.
7. Se o ChatGPT estiver indisponível, a operação manual deve continuar funcionando; não simular que a IA respondeu.

### Separação de responsabilidades
- **Connect/backend:** autentica usuários, consulta banco, carrega histórico, catálogo e configurações, prepara o contexto, valida o resultado e executa ações autorizadas.
- **ChatGPT incorporado:** entende linguagem natural, interpreta mensagens, organiza itens, sugere respostas e devolve dados estruturados conforme as instruções recebidas.
- **Samuel Frutas Bot/WhatsApp:** recebe e envia mensagens e executa automações de atendimento, conforme regras e sessão WhatsApp.
- **Site de configuração:** mantém prompts, regras e arquivos TXT/JSON versionados que o aplicativo consulta e entrega ao ChatGPT.

### Contrato recomendado para organizar pedidos
Solicitar que o ChatGPT devolva campos estruturados, por exemplo: cliente/conversa de origem, itens, produto identificado, quantidade, unidade, observações, itens não identificados, dúvidas e texto original. O backend valida produtos e unidades contra o catálogo oficial. Se houver ambiguidade, o Connect deve pedir confirmação; não completar com preço ou produto inventado.

### O que ainda precisa ser confirmado tecnicamente
O repositório do protótipo e o Bot legado não revelam, por si só, qual é a ponte exata usada pelo aplicativo para incorporar o ChatGPT. Antes de programar essa chamada, o próximo desenvolvedor deve localizar no aplicativo o componente/serviço existente, entender seu contrato de entrada e saída e reutilizá-lo. Não criar endpoint, chave, API ou método imaginário.

## 6. Plano de implementação por fases

1. **Mapear contratos:** revisar o código atual do Bot, confirmar campos/formatos Firestore e definir API versionada para o Connect.
2. **Backend seguro:** autenticação, autorização, validação, endpoints e logs.
3. **Conexão WhatsApp:** status real, QR real, reconexão e sessão única.
4. **Conversas e mensagens:** sincronização, paginação, tempo real e envio/recebimento de texto.
5. **Mídia:** upload/download seguro, imagem, áudio, documentos e reprodução.
6. **Configurações:** sincronizar as seis páginas com o documento config/bot e endpoints oficiais.
7. **Pedidos e operação:** organizador com confirmação humana, encomendas, tarefas, notas e dívidas.
8. **IA com ChatGPT incorporado:** utilizar o ChatGPT que já faz parte da experiência do aplicativo, conforme a integração/ponte disponível no app. Não trocar por Gemini ou Groq por iniciativa própria. O Connect deve preparar e fornecer ao ChatGPT o contexto necessário: mensagens relevantes da conversa, catálogo atualizado, regras comerciais, instruções e formato de saída. As instruções e regras mantidas no site devem ser disponibilizadas em arquivos estáticos TXT/JSON para consulta pelo aplicativo. O ChatGPT recebe esses conteúdos como contexto/instruções; não se deve depender de ele executar JavaScript do site. A resposta estruturada deve voltar ao Connect para revisão humana antes de confirmar pedido ou enviar mensagem. Descobrir e documentar a interface técnica real pela qual o aplicativo incorpora/chama o ChatGPT antes de implementar; não inventar endpoint ou credencial. Testar contexto, catálogo, limites e falhas.
9. **Retenção e auditoria:** política de 40 dias, expurgo de mídia e trilha de ações.
10. **Testes e publicação:** testar em ambiente de homologação, validar celular/desktop, testar falhas e só publicar com autorização.

## 7. Regras para quem continuar o projeto

- Não redesenhar nem reposicionar telas aprovadas sem pedido; preservar a estrutura visual atual.
- Não remover funções existentes ao integrar dados reais.
- Não afirmar que uma integração funciona antes de testar ponta a ponta.
- Não colocar segredos no HTML/JavaScript do navegador.
- Não criar um segundo serviço de WhatsApp se o Bot existente puder ser reutilizado com segurança.
- Não alterar o Samuel Frutas Bot em produção sem autorização explícita.
- Manter o protótipo funcional durante a migração; separar claramente modo demonstração e modo conectado.
- Antes de cada alteração grande, informar quais arquivos serão alterados, o comportamento esperado e como será validado.

## 8. Fontes técnicas revisadas

Repositório SamuelFrutas/SamuelFrutasbot, branch main:
- package.json
- public/admin.html
- src/server.js
- src/whatsapp.js
- src/rules.js
- src/messageIntent.js
- src/products.js
- src/assistant.js
- src/pixReceiptReader.js
- src/pedidos.js
- src/boot.js

Este documento descreve o código examinado nesta revisão. Ao iniciar uma nova etapa, conferir novamente a branch atual, pois o Bot pode ter recebido alterações depois desta documentação.
