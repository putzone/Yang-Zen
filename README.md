# Yang Zen

Jogo de plataformas da Yang, gata branca de olhos verdes e coleira
castanha: 30 níveis em blocos de 10, peixes, cães, poças, almofadas,
estrelas, música por cenário, modo foto e conquistas/tabelas do
Google Play Games.

## Qual é a app oficial?

**`java/` é o jogo.** É a versão Java para PC e Android, com o mesmo
núcleo partilhado, e é dela que sai o AAB para a Google Play
(package `com.putzone.yangzen`).

**`app/` é um invólucro Capacitor provisório, abandonado.** Tem apenas
uma página de arranque e IDs placeholder, mas usa o mesmo package id.
Não compilar nem publicar a partir de `app/` — publicaria a página
provisória em vez do jogo. Está guardado só como registo da tentativa.

## Estrutura

- `java/` — jogo (core partilhado, desktop Swing, Android) — ver `java/README.md`
- `app/` — invólucro Capacitor provisório (não usar para publicar)
- `play-games/` — guia e IDs do Play Games
- `PLANO.md` — plano de publicação na Google Play
- `CONQUISTAS.md` — as 23 conquistas e 4 tabelas
- `FICHA-LOJA.md` — textos da ficha da loja
- `O-QUE-FALTA.md` — lista do que falta (verificar a data; pode estar ultrapassada)
