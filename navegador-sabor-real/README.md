# Sabor Real Connect — navegador experimental

Este diretório contém o protótipo visual do conceito de navegador próprio com WhatsApp Web e ferramentas Sabor Real integradas.

## O que esta página demonstra
- Janela de navegador com endereço do WhatsApp Web.
- Conversa fictícia para demonstrar seleção de mensagens.
- Painel lateral integrado do organizador.
- Montagem de texto para conferência e cópia.

**Esta página é uma simulação visual. Não lê nem acessa conversas reais.**

## Teste técnico real
O projeto Android em `android/` abre `https://web.whatsapp.com` dentro de um Android WebView e injeta uma pequena barra de ferramentas própria. O objetivo inicial é verificar:
1. Se o WhatsApp Web abre no WebView.
2. Se a tela de QR Code e o login funcionam.
3. Se o WebView mantém a sessão por cookies.
4. Se o botão de ferramenta consegue receber texto selecionado da página.

## Limites e segurança
- O WhatsApp pode bloquear ou não suportar WebView incorporado. Não há garantia de funcionamento.
- A estrutura interna do WhatsApp Web muda; qualquer integração por DOM pode quebrar.
- O protótipo não automatiza envio, não clica em Enviar e não tenta contornar mecanismos de segurança.
- Se o WebView for bloqueado, a alternativa técnica será usar navegador compatível (Chrome Custom Tab ou navegador externo) e um fluxo de compartilhamento/cópia — mas isso não permite o mesmo plugin injetado dentro da página.

## Abrir protótipo visual
Depois do deploy do GitHub Pages:
`https://samuelfrutas.github.io/samuel-prototipos/navegador-sabor-real/`
