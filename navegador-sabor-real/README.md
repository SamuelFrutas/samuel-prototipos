# Sabor Real — Organizador de Pedidos (Web)

Aplicação web instalável (PWA) para celular. Esta versão não exige APK.

## O que funciona
- Colar texto copiado do WhatsApp e separar as linhas em mensagens selecionáveis.
- Receber texto compartilhado pelo menu Compartilhar do Android, quando o navegador e o app de origem oferecerem essa opção.
- Montar e editar um pedido antes de copiar ou compartilhar.
- Abrir o WhatsApp Web em outra aba.
- Cache básico para reabrir a interface quando estiver sem conexão após a primeira visita.

## Limite importante
O navegador não pode ler automaticamente o conteúdo privado de uma conversa do WhatsApp Web nem controlar o envio. Por isso, o usuário copia ou compartilha as mensagens e revisa o resultado. O envio permanece manual.

## Instalar no Android
1. Abra a aplicação em uma origem HTTPS no Chrome.
2. Use o menu do navegador e escolha **Instalar app** ou **Adicionar à tela inicial**.
3. Para compartilhar texto, no WhatsApp use **Compartilhar** se a opção estiver disponível e escolha Sabor Real. Caso contrário, copie e cole o texto no campo do app.

## Arquivos
- `index.html`: interface e lógica do organizador.
- `manifest.webmanifest`: identidade PWA e destino de compartilhamento.
- `sw.js`: cache offline e tratamento do compartilhamento.
- `icon.svg`: ícone.
