# Yang Zen — versão Java (PC e Android)

O jogo de plataformas da Yang, a gata branca de olhos verdes e coleira
castanha, refeito em **Java** para correr no PC e no Android com o
mesmo código de jogo.

- 30 níveis longos em blocos de 10 (só um bloco visível de cada vez;
  completar o nível 10 revela os 11–20 e o 20 revela os 21–30)
- Desbloqueio nível a nível e bloco a bloco; bloqueados a cinzento
  com cadeado
- Dificuldade em ciclos: fácil no início de cada bloco, sobe até ao
  10.º nível, e o bloco seguinte volta a começar fácil
- Menu estilo PlayStation: fila de tiles, título grande, botão Jogar
  em pílula branca, símbolos △○×□ no fundo
- Peixes, cães (pisar por cima!), poças, almofadas/molas, plataformas
  móveis, pontos de controlo, novelo de vida extra, estrelas
- Salto variável (toque curto = saltinho, segurar = salto completo),
  coyote time e memória do botão
- Sons sintetizados sem ficheiros: a Yang mia nas interações
  ("Mrrp!"), bufa aos cães e mia sofrido ao perder uma vida
- Progresso guardado: níveis, peixes, estrelas, pontos e volumes

## Estrutura

```
yang-zen-java/
├── core/       Núcleo em Java puro, partilhado (lógica, níveis,
│               física, progresso, desenho, conquistas)
├── desktop/    Versão PC: Swing/Java2D, teclado e rato
├── android/    Versão Android: Activity + SurfaceView, toque,
│               SharedPreferences, ponte Play Games
├── compilar-pc.sh / compilar-pc.bat
└── README.md
```

A ideia central para aprenderes: o núcleo (`core`) não sabe se está
no PC ou no telemóvel. Ele pede desenho através da interface `Draw`
e sons através de eventos `SoundEvent`; cada plataforma implementa
essas peças com a sua biblioteca (Java2D no PC, Canvas no Android).
O código está comentado em português, de forma simples — começa por
`core/.../Game.java` e `LevelGenerator.java`.

## Correr no PC

Precisas de Java 17 ou superior (JDK). Depois:

- Linux/macOS: `./compilar-pc.sh`
- Windows: `compilar-pc.bat`

Ou à mão:

```sh
mkdir -p build/classes
find core/src/main/java desktop/src/main/java -name '*.java' > build/fontes.txt
javac -encoding UTF-8 -d build/classes @build/fontes.txt
java -cp build/classes com.putzone.yangzen.desktop.Main
```

Controlos: ← → andar · Espaço/↑ saltar (segurar = mais alto) ·
↓ descer/queda rápida · Enter confirmar · P/Esc pausa ·
1–9,0 escolher nível do bloco · F ecrã inteiro · M silenciar.
O progresso fica em `~/.yang-zen/progresso.txt`.

## Abrir no Android Studio

1. Instala o Android Studio e abre a pasta `android/` como projeto.
2. O módulo `:core` é incluído automaticamente (ver
   `android/settings.gradle`); a app depende dele.
3. Liga o telemóvel (ou usa um emulador horizontal) e prime ▶ Run.
   A app arranca em ecrã inteiro horizontal, com botões táteis
   grandes: ◀ ▶ à esquerda, salto e descer à direita, pausa em cima.
4. Para gerar o ficheiro para a Play Store: Build → Generate Signed
   App Bundle, com a tua chave de upload (guardada fora do projeto).

Identidade: nome **Yang Zen**, package `com.putzone.yangzen`,
gratuita, sem anúncios, `targetSdk 36` (exigido pela Google Play
para apps novas em 2026).

## Play Games (pontos e conquistas)

A ponte está em `android/.../PlayGamesBridge.java`, com as 23
conquistas e 4 tabelas de `../yang-zen-playstore/CONQUISTAS.md` como
chaves internas e IDs placeholder `TODO_...`. Falta, por ordem:

1. Criar a app e o projeto Play Games na Play Console.
2. Criar conquistas/tabelas (rascunho primeiro) e copiar os IDs
   reais gerados para `PlayGamesBridge` e `strings.xml`
   (`play_games_app_id`).
3. Descomentar a dependência `play-services-games-v2` em
   `android/app/build.gradle` e trocar os métodos TODO pelas chamadas
   reais do SDK. O jogo já chama `syncProgress()` no fim de cada
   nível, por isso o resto fica ligado de uma vez.

## O que falta / próximos passos

- Ícone da app com a Yang e gráfico de destaque para a loja
  (hoje a app usa o ícone predefinido do Android).
- Música de fundo por cenário (os efeitos e miados já existem;
  a música da versão web ainda não foi portada).
- Painel de volumes dentro do jogo (os volumes já são guardados
  no progresso; falta o ecrã com sliders).
- Ligar o SDK do Play Games com os IDs reais (ver acima).
- Teste fechado na Play Console: 12+ testadores durante 14 dias
  antes de produção (ver `../yang-zen-playstore/PLANO.md`).

## Notas de aprendizagem

- `LevelGenerator` mostra como gerar 30 níveis com um ciclo e uma
  semente fixa (`Random`), e como a dificuldade em ciclos sai de
  `index % 10`.
- `Game.updatePlaying` é um bom sítio para veres física simples:
  velocidade, gravidade, colisões eixo a eixo.
- `Progress.toText/fromText` mostra serialização simples sem
  bibliotecas — o mesmo formato serve PC e Android.
