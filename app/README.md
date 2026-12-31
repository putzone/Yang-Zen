# Yang Zen — app Android (Capacitor) [ABANDONADO / NÃO PUBLICAR]

> **NÃO COMPILAR NEM PUBLICAR A PARTIR DESTA PASTA.**
> A app oficial/publicável é `../java/android/` (Java, mesma identidade `com.putzone.yangzen`).
> Este diretório é apenas um registo de uma tentativa provisória em Capacitor.

Projeto criado a 2026-12-30. App gratuita, sem anúncios.
Nome: **Yang Zen** · Package id: **`com.putzone.yangzen`** (confirmado por
Alexandre; fica definitivo após a primeira publicação) · Orientação:
horizontal fixa (`sensorLandscape`) · versionName `1.0.0`, versionCode `1`.

Plano completo: [`../PLANO.md`](../PLANO.md) ·
Conquistas/tabelas: [`../CONQUISTAS.md`](../CONQUISTAS.md) ·
Ficha da loja: [`../FICHA-LOJA.md`](../FICHA-LOJA.md)

## Estado

- Estrutura Capacitor 9.2.1 completa, com projeto `android/` gerado
  (`targetSdkVersion` 37, acima do mínimo API 36 exigido pela Google Play
  para apps novas desde 31-08-2026).
- `www/` tem uma **página de arranque provisória, claramente marcada**:
  o jogo atual vive como artefacto web com servidor (progresso guardado
  no servidor) e não pode ser exportado diretamente para um ficheiro.
  Falta exportar/criar a versão web autónoma do jogo (HTML/CSS/JS +
  assets, progresso em armazenamento local da app, foto da Yang) e
  colocá-la em `www/`, substituindo `index.html`.
- Google Play Games **preparado, ainda sem plugin nativo**:
  - `www/js/play-games-config.js` — as 23 conquistas e 4 tabelas de
    `../CONQUISTAS.md` como constantes, com IDs placeholder `TODO_...`
    para mapear depois dos IDs reais gerados pela Play Console.
  - `www/js/play-games.js` — ponte com `signIn`, `unlockAchievement`,
    `incrementAchievement`, `submitScore`, `showAchievements` e
    `showLeaderboards`; sem IDs reais resolve sem fazer nada e nunca
    bloqueia o jogo (login opcional).
  - `android/app/src/main/res/values/play_games.xml` — sítio do ID do
    projeto Play Games, vazio de propósito até existir na Play Console.

## Compilação: o que falta neste ambiente

Verificado a 2026-12-30 nesta máquina: Node v24.22.1 e npm 10.9.4
presentes; **sem Java e sem Android SDK**, por isso não foi possível
compilar APK/AAB aqui. Erro exato do Gradle:

```
ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
```

Para compilar (num PC com Android Studio, ou instalando as ferramentas):

1. Instalar **JDK 21** (o exigido pelo Android Gradle Plugin atual) e
   definir `JAVA_HOME`.
2. Instalar o **Android SDK** (via Android Studio ou command-line tools):
   platform `android-37`, build-tools atuais, platform-tools; aceitar as
   licenças (`sdkmanager --licenses`) e definir `ANDROID_HOME`.
3. `npm install`
4. `npx cap sync android`
5. Debug (APK para testar no telemóvel):
   `cd android && ./gradlew assembleDebug`
   → `android/app/build/outputs/apk/debug/app-debug.apk`
6. Release para a Play (AAB assinado; ver assinatura abaixo):
   `cd android && ./gradlew bundleRelease`
   → `android/app/build/outputs/bundle/release/app-release.aab`

Atalhos: `npm run build:debug` e `npm run build:aab` fazem sync + Gradle.
`npm run open:android` abre o projeto no Android Studio.

## Assinatura (ainda não feita, de propósito)

Não foi criada nenhuma chave de assinatura. A **chave de upload** gera-se
uma única vez, com palavra-passe definida por Alexandre e guardada em
local seguro com cópia de segurança; nunca versionar a keystore nem
palavras-passe no Git (o `.gitignore` já bloqueia `*.keystore`/`*.jks`).
Com o Play App Signing, a Google guarda a chave de assinatura da app.
Ver `../PLANO.md`, Fase 2.

## Próximos passos

1. Exportar a versão web autónoma do jogo para `www/` (progresso local).
2. Compilar e testar num telemóvel real (horizontal, controlos, volumes,
   progresso após fechar/abrir) — precisa de JDK + Android SDK (acima).
3. Ícone adaptativo da Yang e splash screen (hoje são os do Capacitor).
4. Play Console: criar a app, primeiro upload para teste interno,
   configurar Play Games Services e mapear os IDs reais em
   `www/js/play-games-config.js` + `play_games.xml`, registar SHA-1
   (debug, upload, assinatura da app) e ligar o plugin nativo.
5. Teste fechado com 12+ testadores durante 14 dias antes de produção
   (conta pessoal nova) — recrutar testadores cedo.
