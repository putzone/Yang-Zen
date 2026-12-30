# Yang Zen — Plano para publicar na Google Play com Play Games

Preparado a 2026-12-30. Estado: **preparação apenas**. Nada foi publicado,
nenhuma conta foi acedida, nenhum dinheiro foi gasto.

O jogo: plataformas 2D com a Yang (gata branca, olhos verdes, coleira
castanha), 30 níveis longos em 3 blocos de 10 (só um bloco visível de cada
vez; completar o nível 10 revela os 11–20 e o 20 revela os 21–30),
desbloqueio nível a nível, dificuldade em ciclos (fácil no início de cada
bloco, sobe até ao 10.º nível do bloco), menu estilo PlayStation,
horizontal no Android, música por cenário, miados nas interações, volumes
individuais e progresso guardado.

## Decisão principal: Capacitor (recomendado) vs TWA

### Capacitor — recomendado

O jogo web é empacotado dentro de uma app Android nativa (WebView +
ponte para APIs nativas via plugins).

Vantagens:
- Acesso a APIs nativas por plugins, incluindo **Google Play Games
  Services** (conquistas, tabelas, login de jogador) — requisito central
  deste plano.
- Jogo incluído no pacote: funciona offline, arranque rápido, sem
  depender de um site alojado.
- Controlo total de orientação (horizontal), ecrã inteiro, botão voltar,
  vibração, etc.
- Atualizações do jogo vão em novas versões da app (AAB), revistas pela
  Google — previsível.

Limitações:
- É preciso um projeto Android (Android Studio/Gradle) e compilar o AAB
  assinado em cada versão.
- O plugin de Play Games para Capacitor é da comunidade (ou ponte própria
  pequena em Kotlin/Java); é preciso testar bem o login e os IDs.
- O progresso hoje guardado no servidor da versão web passa a guardar-se
  localmente na app (e, opcionalmente, sincronizar via Play Games Saved
  Games mais tarde).

### TWA (Trusted Web Activity) — não recomendado para este objetivo

Uma app fina que abre o site do jogo em ecrã inteiro no Chrome, com
verificação por Digital Asset Links.

Vantagens:
- Quase sem código nativo; atualizar o site atualiza o jogo sem nova
  versão na loja.

Limitações (decisivas aqui):
- Sem ponte nativa geral: **não dá acesso prático ao Play Games Services**
  (conquistas/tabelas/login), nem a outras APIs nativas.
- Depende de o jogo estar alojado publicamente em HTTPS com PWA
  (manifest, service worker, ícones) e do `assetlinks.json` com a
  impressão digital da chave de assinatura da Play.
- Primeira abertura depende de rede; risco de rejeição se parecer apenas
  um invólucro de site sem experiência de app.

**Conclusão: Capacitor.** É o único caminho dos dois que cumpre o pedido
de pontos/conquistas e tabelas do Play Games.

## Identidade da app

- Nome: **Yang Zen**
- Package id (applicationId) confirmado por Alexandre a 2026-12-30: **`com.putzone.yangzen`**
  - Atenção: o package id fica **definitivo** após a primeira publicação
    e não pode ser reutilizado noutra app. Confirmar antes do primeiro
    upload.
- Versão inicial sugerida: versionName `1.0.0`, versionCode `1`
  (o versionCode tem de subir em cada upload).

## Requisitos atuais verificados (2026-12-30)

- **Target API:** desde 31 de agosto de 2026, apps novas e atualizações
  para telemóvel/tablet têm de visar **Android 16 (API 36) ou superior**
  para serem submetidas à Google Play. A extensão até 1 de novembro de
  2026 já passou. Usar uma versão atual do Capacitor/Android Studio que
  já vise API 36 e não baixar o `targetSdkVersion`.
  Fonte: Play Console Help, «Target API level requirements for Google
  Play apps» — https://support.google.com/googleplay/android-developer/answer/11926878
- **Teste fechado obrigatório (contas pessoais novas):** contas pessoais
  de programador criadas depois de 13 de novembro de 2023 têm de correr
  um **teste fechado com pelo menos 12 testadores opted-in continuamente
  durante 14 dias** antes de poderem pedir acesso a produção. Quem sair
  e voltar a entrar recomeça a contagem dos 14 dias. Depois do teste,
  pede-se o acesso a produção no Dashboard da Play Console, respondendo
  a perguntas sobre o teste e a prontidão da app. Contar, no mínimo,
  cerca de 3 semanas entre o primeiro testador e a app pública.
  Fonte: Play Console Help, «App testing requirements for new personal
  developer accounts» — https://support.google.com/googleplay/android-developer/answer/14151465?hl=en
  - A conta do Alexandre é pessoal e recente (registo em dezembro de
    2026, identidade validada a 2026-12-30), por isso **este requisito
    aplica-se** salvo confirmação em contrário na Play Console.
- **Formato:** apps novas publicam-se como **Android App Bundle (AAB)**,
  não APK.
- **Ficha da loja:** nome até 30 carateres, descrição curta até 80,
  descrição longa até 4000; ícone 512×512 PNG; gráfico de destaque
  1024×500 sem transparência; pelo menos 2 capturas de ecrã de telemóvel
  (até 8); categoria, tags, email de contacto e política de privacidade
  pública (URL) também ligada dentro da app. Declarações em «Conteúdo da
  app»: política de privacidade, anúncios (sim/não), classificação de
  conteúdo (questionário), público-alvo e formulário de **Segurança dos
  dados** (obrigatório mesmo sem recolha de dados).
  Fontes (resumos de dezembro de 2026 das páginas da Google):
  https://appscreendesign.com/blog/google-play-store-listing-requirements/
  e https://screenshipper.com/blog/google-play-store-listing-requirements
- **Play Games Services:** é preciso criar o projeto de jogo na Play
  Console (Grow users → Play Games Services → Setup and management →
  Configuration), o que cria/associa um projeto Google Cloud e pede ecrã
  de consentimento OAuth; criar conquistas e tabelas (ver
  `CONQUISTAS.md`); registar credenciais Android (package name + SHA-1)
  para cada chave que assina builds testadas: chave de debug, chave de
  upload e, a mais importante, a **chave de assinatura da app** da Play
  (só existe depois do primeiro upload do AAB; o SHA-1 está em Test and
  release → App integrity → Play app signing). Conquistas publicadas não
  podem ser apagadas — criar primeiro como rascunho e rever.
  Fontes: https://syeds.blog/google-play-games-services-godot/ (ordem de
  configuração e as três chaves) e
  https://docs.flutter.dev/cookbook/games/achievements-leaderboard
  (configuração, IDs e publicação das conquistas/tabelas).

## Passos, por ordem

### Fase 0 — Decisões (Alexandre)
1. Nome **Yang Zen** e package id `com.putzone.yangzen` confirmados a 2026-12-30.
2. Confirmado a 2026-12-30: app gratuita e sem anúncios; compras na app por confirmar (assumido sem
   neste plano; muda declarações e políticas se não for).
3. Decidir email de contacto/suporte público da ficha e onde alojar a
   política de privacidade (pode ser uma página simples no site
   PutZone/my-zone).
4. Arranjar **pelo menos 12 testadores** com contas Google/Android
   dispostos a ficar no teste fechado 14 dias seguidos (ideal: 15–20,
   para margem). Amigos/família chegam; precisam de aceitar o convite
   (opt-in) e manter a app instalada.

### Fase 1 — Empacotar com Capacitor (sem contas)
5. Exportar o jogo para uma versão web autónoma (HTML/CSS/JS + assets),
   sem depender do servidor atual: progresso em armazenamento local da
   app, sons sintetizados como hoje, foto da Yang incluída.
6. Criar projeto Capacitor: `appId = com.putzone.yangzen`,
   `appName = Yang Zen`, pasta web com o jogo; `npx cap add android`.
7. Ajustes Android: orientação horizontal fixa, ecrã inteiro, ícone
   adaptativo da Yang, splash screen, botão voltar = pausa/menu,
   `targetSdkVersion` 36 (ou superior), versionName/versionCode.
8. Integrar Play Games (plugin Capacitor da comunidade ou ponte própria):
   login automático do jogador (Play Games v2), desbloquear conquistas,
   enviar pontuações, abrir ecrãs de conquistas/tabelas a partir do menu.
   Os IDs reais vêm da Play Console (Fase 3); até lá, usar os IDs
   sugeridos em `CONQUISTAS.md` como chaves internas e mapear depois.
9. Testar localmente num telemóvel Android real (o VOG-L29 serve):
   arranque, horizontal, controlos táteis, volumes, progresso após
   fechar/abrir, desempenho nos 30 níveis.

### Fase 2 — Assinatura e primeiro AAB
10. Gerar a **chave de upload** (keystore) uma única vez, com palavra-passe
    definida pelo Alexandre e guardada em local seguro com cópia de
    segurança. Nunca versionar a keystore nem as palavras-passe no Git.
    Com o **Play App Signing**, a Google guarda a chave de assinatura da
    app; a chave de upload só assina os uploads e pode ser reposta pela
    Play Console se se perder.
11. Compilar o **AAB de release assinado** (`bundleRelease`) e guardar
    junto das notas da versão.

### Fase 3 — Play Console e Play Games (conta do Alexandre)
12. Na Play Console, criar a app: nome Yang Zen, idioma predefinido
    pt-PT, tipo **Jogo**, gratuita, declarações iniciais.
13. Primeiro upload do AAB para **teste interno** (aceitar Play App
    Signing). Isto fixa o package id e cria a chave de assinatura da app.
14. Configurar **Play Games Services**: criar o projeto de jogo,
    consentimento OAuth (nome Yang Zen, audiência externa, email de
    suporte), criar conquistas e tabelas de `CONQUISTAS.md` como
    rascunho, registar credenciais SHA-1 (debug, upload e assinatura da
    app), adicionar contas de teste do Play Games, publicar as
    conquistas/tabelas quando estiverem certas.
15. Ligar os IDs reais do Play Games no código, recompilar AAB
    (versionCode +1) e voltar a testar login/conquistas/tabelas com uma
    conta de teste.
16. Preencher ficha da loja com `FICHA-LOJA.md`, ícone 512×512, gráfico
    1024×500 e capturas de ecrã horizontais do jogo real.
17. Declarações: política de privacidade (URL pública + ligação na app),
    Segurança dos dados (declarar o que o Play Games trata: identidade do
    jogador/pontuações, conforme a integração final), classificação de
    conteúdo, público-alvo, anúncios = não (se confirmado), acesso à app
    (sem login obrigatório para jogar; o Play Games é opcional).

### Fase 4 — Testes
18. **Teste interno** rápido (equipa/Alexandre) para validar instalação,
    login Play Games e desbloqueio de conquistas na build da Play.
19. **Teste fechado**: convidar os 12+ testadores, garantir opt-in
    contínuo de pelo menos 12 durante **14 dias**, recolher feedback e
    corrigir (novos AABs não reiniciam a contagem, desde que os
    testadores se mantenham opted-in).
20. Pedir **acesso a produção** no Dashboard, respondendo às perguntas
    sobre o teste; aguardar a revisão da Google.

### Fase 5 — Produção
21. Criar release de produção com o AAB final, notas da versão em pt-PT,
    enviar para revisão e, após aprovação, publicar (pode ser faseado).
22. Pós-lançamento: vigiar crashes/ANRs na Play Console, responder a
    avaliações, e só depois pensar em extras (Saved Games para sincronizar
    progresso, mais blocos de níveis, versão iOS).

## Riscos e notas

- O maior tempo de espera é o teste fechado (14 dias + revisão do pedido
  de produção). Começar a recrutar testadores cedo encurta o caminho.
- Conquistas publicadas no Play Games não se apagam; rever nomes/pontos
  antes de publicar (ver `CONQUISTAS.md`).
- Se a app for dirigida a crianças, aplicam-se políticas extra
  (Famílias). Assumido público geral; confirmar na Fase 0.
- Sem anúncios/compras, não é preciso Play Billing nem conta de
  comerciante para vender; se um dia houver compras, isso muda.
