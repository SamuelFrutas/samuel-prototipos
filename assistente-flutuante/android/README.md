# Sabor Real Assistente — Android

Protótipo nativo do botão flutuante e organizador de pedidos.

## Recursos
- Botão flutuante ativado manualmente.
- Importação de texto por seleção Android (quando o app de origem oferece PROCESS_TEXT) ou pela área de transferência.
- Organizador local inicial, sem IA.
- Tela experimental do ChatGPT em WebView, com tentativa de preencher a instrução e as mensagens usando o parâmetro `prompt`.
- Alternativa para abrir o aplicativo oficial ChatGPT com o texto compartilhado.
- Botão para retornar ao WhatsApp após copiar manualmente a resposta do ChatGPT.

## Limitações conhecidas do protótipo
- O Android não oferece uma API comum para outro app acionar o comando Copiar dentro do WhatsApp. Para mensagens selecionadas como mensagens inteiras, talvez ainda seja necessário tocar em Copiar no próprio WhatsApp. A importação pela área de transferência só lê o texto depois que ele foi copiado.
- A abertura do ChatGPT com texto pré-preenchido via URL não é uma integração oficial garantida pela OpenAI. O WebView pode exigir login próprio e a página pode mudar. A alternativa é abrir o app oficial pelo compartilhamento.
- A resposta precisa ser copiada manualmente no ChatGPT antes de tocar em “Enviar resposta ao cliente”. O botão retorna ao WhatsApp; o usuário cola e confirma o envio. O app não envia mensagens sozinho.
- Respostas rápidas ainda não foram implementadas.

## Build
Abra a pasta `android` no Android Studio e execute `assembleDebug`. O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.
