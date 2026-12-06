# Protótipo — Samuel Frutas • Modo Entregador

Protótipo web de avaliação do aplicativo Android original **Samuel Frutas — Modo Entregador**.

## Escopo desta pasta
- Interface escura azul-marinho, painéis azul-escuros e ações verdes.
- Fluxo de cadastro em três etapas: Local, Pagamento e Revisão.
- Lista diária de entregas pendentes e realizadas, busca, edição e exclusão.
- Finalização com resultado do pagamento, forma de pagamento, caixinha e observação.
- Resumo Meu Dia e ferramentas locais de backup JSON.

## Dados e isolamento
- Os dados ficam no armazenamento local do navegador (localStorage), sob a chave `samuel_entregador_prototipo`.
- Nenhum dado demonstrativo é criado automaticamente. A tela inicial começa vazia até registrar entregas.
- Não há conexão com Firebase, Firestore ou banco de produção.
- Exportação e importação de backup são locais.

## Limites conhecidos
- A sincronização é apenas uma demonstração visual; não envia nem recebe dados.
- Este projeto é um protótipo web, não um APK Android.
- O comportamento visual e os fluxos são aproximados do APK de referência; recursos nativos Android e sincronização real não estão implementados.
