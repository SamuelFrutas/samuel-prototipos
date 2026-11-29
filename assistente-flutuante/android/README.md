# Sabor Real Assistente — Android

Primeira versão nativa do botão flutuante e organizador de pedidos.

## Recursos
- Ativação manual da permissão de sobreposição.
- Botão flutuante sobre outros aplicativos.
- Importação manual do texto copiado no WhatsApp.
- Organização inicial sem IA, com edição do resultado e cópia.

## Limitação desta versão
O Android não permite que um app leia livremente as mensagens de outro app. O usuário precisa copiar as mensagens e importá-las voluntariamente. Não há captura em segundo plano nem integração automática com WhatsApp.

## Build
Abra a pasta `android` no Android Studio e execute a tarefa `assembleDebug`. O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.
