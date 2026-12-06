# Protótipo — Samuel Frutas • Modo Entregador

Protótipo web de reconstrução do aplicativo Android original **Samuel Frutas — Modo Entregador**.

## Referência de comportamento e visual
- APK original e código-fonte Android do repositório `sistema-entregas-samuel-frutas`.
- Interface escura azul-marinho, painéis azul-escuros, contornos azul-petróleo e verde para ações principais.
- Fluxo de cadastro original em três etapas: Local, Pagamento e Revisão.

## Funcionalidades implementadas no protótipo
- Tela inicial com status, resumo de hoje, pendentes, realizadas, Meu Dia, sincronização e modo offline.
- Cadastro em três etapas, com validações de endereço e situação do pagamento.
- Opções de prédio sem bloco, bloco com letras e entrega sem endereço.
- Revisão e confirmação do cadastro.
- Lista de pendentes com numeração, cores por situação de pagamento e busca.
- Edição e exclusão com confirmação.
- Finalização da entrega com resultado pago/não pago, forma de pagamento, caixinha e observação.
- Entregas realizadas e busca.
- Meu Dia, ganhos por entrega configuráveis localmente e caixinhas.
- Tela de sincronização simulada e backup JSON para exportação/importação.

## Armazenamento e segurança
- HTML, CSS e JavaScript sem framework.
- IndexedDB local, com banco separado chamado `samuel_entregador_prototipo`.
- Não conecta ao Firebase, Firestore ou banco de produção.
- Dados de demonstração são inseridos apenas quando o banco local está vazio.
- Limpar os dados do navegador remove os dados locais do protótipo.

## Limites desta etapa
O protótipo reproduz a interface e os fluxos de trabalho do APK, mas não replica a infraestrutura Android/Firebase. A sincronização nesta versão é apenas demonstrativa. A instalação como PWA e a integração futura devem ser feitas em etapas separadas, mantendo o isolamento dos dados de produção.
