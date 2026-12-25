# FRONTEIRAS — Comando Estratégico

Protótipo jogável de estratégia por turnos, ambientado em um conflito inteiramente fictício.

## Abrir o jogo
Depois de publicar a branch na raiz do GitHub Pages, abra `/jogo-guerra/`. O protótipo também pode ser executado localmente abrindo `index.html` em um navegador moderno.

## Sistemas implementados
- Mapa em grade com planícies, florestas, colinas, água e cidades.
- Névoa de guerra e exploração por unidades de reconhecimento.
- Unidades com funções e atributos distintos.
- Ordens de movimento, confronto abstrato, ocupação de objetivos, proteção e exploração.
- Créditos, recrutamento, moral, integridade, experiência e abastecimento territorial.
- Resposta automatizada da coalizão rival.
- Vitória por influência ou controle simultâneo de objetivos.

## Filosofia de design
O jogo combina quatro camadas: estratégia (objetivos de campanha), operações (controle de regiões e abastecimento), tática abstrata (ordens por unidade) e sustentação (economia, moral e recuperação). Informação incompleta força reconhecimento e adaptação. O combate é resolvido por atributos de jogo, terreno e fatores aleatórios; não representa instruções militares reais.

## Próximas evoluções
1. Tutorial interativo e dificuldade configurável.
2. Campanhas com mapas e objetivos variados.
3. Diplomacia, negociação e eventos narrativos.
4. Save/load local e histórico de campanha.
5. Multiplayer assíncrono e editor de cenários.
6. Melhorias de acessibilidade e testes em telas pequenas.

## Execução
Sem dependências, servidor ou chaves externas: HTML, CSS e JavaScript puros.
