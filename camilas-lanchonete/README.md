# Camila's Lanchonete Delivery — protótipo

Protótipo inicial de cardápio online e painel administrativo.

## Abrir o protótipo

Depois de publicar esta branch/pasta no GitHub Pages, o endereço será:

`https://samuelfrutas.github.io/samuel-prototipos/camilas-lanchonete/`

## Acesso administrativo de demonstração

- Usuário: `admin`
- Senha: `123456`

## O que já está incluído

- Cardápio com categorias, busca e carrinho.
- Produtos iniciais transcritos das imagens fornecidas.
- Personalização de açaí (até cinco complementos, frutas e calda).
- Resumo do pedido, dados do cliente e envio formatado para WhatsApp.
- Painel com cadastro, edição e exclusão de produtos.
- Upload de foto do produto.
- Cadastro de categorias.
- Anúncio promocional na página inicial.
- Configuração do WhatsApp e taxa de entrega.
- Persistência local via IndexedDB.

## Limitações importantes do protótipo

Os dados ficam no IndexedDB do navegador e não são compartilhados entre dispositivos. O login é apenas demonstrativo e não oferece segurança real. Fotos também ficam armazenadas localmente no navegador. Antes de usar em produção, migrar dados e autenticação para Firebase/Firestore e Storage, configurar regras de segurança e validar o fluxo completo de pedidos.

## Publicação

O projeto está isolado na pasta `camilas-lanchonete/` e nesta branch de protótipo, sem substituir os demais protótipos do repositório.
