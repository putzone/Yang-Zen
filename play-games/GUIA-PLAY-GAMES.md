# Yang Zen — Guia Play Games (passo a passo)

Preparado a 2026-12-30. O código já está ligado (SDK Play Games v2,
login silencioso, botões Conquistas/Tabelas no menu); falta só criar o
projeto na tua conta da Play Console e colar os IDs reais. Segue por
ordem; são cerca de 30–45 minutos, a maior parte a criar conquistas.

> ⚠️ Cria tudo primeiro como **rascunho**. Conquistas e tabelas
> publicadas **não podem ser apagadas** (só escondidas). Confirma nomes,
> pontos e passos antes de publicar.

## 1. Criar o projeto Play Games e ligar a app

1. Abre a [Play Console](https://play.google.com/console) e entra na app **Yang Zen**.
2. Menu esquerdo: **Aumentar número de utilizadores → Play Games Services → Configuração e gestão → Configuração**.
3. Escolhe **Criar um novo projeto do Play Games Services** (não reutilizar outro).
4. Nome do projeto: `Yang Zen`. Categoria: **Jogo**. Guarda.
5. Na mesma página, em **Credenciais**, adiciona uma credencial **Android**:
   - Nome: `Yang Zen Android`
   - Nome do pacote: `com.putzone.yangzen`
   - Impressão digital SHA-1: a da tua **chave de upload** (ver passo 2).
6. Adiciona uma **segunda credencial Android** igual, mas com a SHA-1 da
   **chave de assinatura da app** da Play (passo 2). Sem isto, o login
   funciona no teu telemóvel de teste mas falha para quem instala da loja.
7. Anota o **ID do projeto** (número com 12+ dígitos, aparece no topo da
   página de configuração). É o valor para `play_games_app_id` (passo 5).

## 2. Obter as duas impressões digitais SHA-1

**Chave de assinatura da Play** (a mais importante):
Play Console → Yang Zen → **Teste e lançamento → Configuração → Assinatura de apps**.
Copia a **SHA-1 do certificado da chave de assinatura da app**.

**Chave de upload** (a que criaste no Android Studio):
na mesma página, copia a **SHA-1 do certificado da chave de upload**.
Em alternativa, no PC:

```text
keytool -list -v -keystore CAMINHO\da\tua\chave.jks -alias yangzen
```

e copia a linha `SHA1:`. Nunca partilhes a palavra-passe da chave.

## 3. Criar as 23 conquistas

Play Console → **Play Games Services → Configuração e gestão → Conquistas → Criar conquista**.

Para cada linha da tabela: nome, descrição, ícone
(`play-games/icones-conquistas/<chave>.png`, 512×512), pontos e tipo.
Nas **incrementais**, define o número de passos indicado. Deixa
**"Oculta até ser desbloqueada" desligado** em todas. Guarda como
rascunho e anota o **ID gerado** (formato `CgkI...`) ao lado da chave.

| Chave interna | Nome | Descrição | Tipo / passos | Pontos | Ícone |
|---|---|---|---|---|---|
| `primeiro_salto` | Primeiro salto | Termina o nível 1. | Normal | 5 | primeiro_salto.png |
| `patinhas_no_jardim` | Patinhas no jardim | Termina os 5 primeiros níveis. | Normal | 10 | patinhas_no_jardim.png |
| `bloco_1_completo` | Primeiro bloco completo | Termina os níveis 1 a 10 e revela o bloco seguinte. | Normal | 25 | bloco_1_completo.png |
| `meio_caminho` | Meio caminho andado | Termina o nível 15. | Normal | 15 | meio_caminho.png |
| `bloco_2_completo` | Segundo bloco completo | Termina os níveis 11 a 20 e revela o bloco final. | Normal | 50 | bloco_2_completo.png |
| `quase_la` | Quase lá, Yang | Termina o nível 25. | Normal | 25 | quase_la.png |
| `yang_zen_completo` | Yang Zen | Termina os 30 níveis. A Yang chegou a casa! | Normal | 100 | yang_zen_completo.png |
| `primeiro_peixe` | Primeiro peixe | Apanha o teu primeiro peixe. | Incremental / 1 | 5 | primeiro_peixe.png |
| `cem_peixes` | Cem peixes | Apanha 100 peixes no total. | Incremental / 100 | 15 | cem_peixes.png |
| `quinhentos_peixes` | Banquete de peixes | Apanha 500 peixes no total. | Incremental / 500 | 40 | quinhentos_peixes.png |
| `mil_peixes` | Mil peixes | Apanha 1000 peixes no total. | Incremental / 1000 | 75 | mil_peixes.png |
| `nivel_limpo` | Nível limpo | Apanha todos os peixes de um nível. | Normal | 20 | nivel_limpo.png |
| `bloco_limpo` | Bloco limpo | Apanha todos os peixes dos 10 níveis de um bloco. | Normal | 60 | bloco_limpo.png |
| `tres_estrelas` | Três estrelas | Termina um nível com 3 estrelas. | Normal | 10 | tres_estrelas.png |
| `dez_vezes_tres` | Brilho constante | Termina 10 níveis com 3 estrelas. | Incremental / 10 | 40 | dez_vezes_tres.png |
| `bloco_perfeito` | Bloco perfeito | Termina os 10 níveis de um bloco com 3 estrelas. | Normal | 75 | bloco_perfeito.png |
| `tudo_perfeito` | Zen perfeito | Termina os 30 níveis com 3 estrelas. | Normal | 150 | tudo_perfeito.png |
| `salta_caes` | Salta-cães | Salta em cima de 25 cães no total. | Incremental / 25 | 15 | salta_caes.png |
| `sem_molhar` | Sem molhar as patinhas | Termina um nível sem cair em nenhuma poça. | Normal | 15 | sem_molhar.png |
| `intacta` | Intacta | Termina um nível sem perder nenhuma vida. | Normal | 20 | intacta.png |
| `sete_vidas` | Sete vidas | Recupera uma vida com um novelo de lã. | Normal | 5 | sete_vidas.png |
| `mola_zen` | Mola zen | Usa almofadas de salto 50 vezes. | Incremental / 50 | 10 | mola_zen.png |
| `regresso` | De volta ao jardim | Volta a jogar num dia diferente do primeiro. | Normal | 5 | regresso.png |

Total: 23 conquistas, 790 pontos.

## 4. Criar as 4 tabelas de classificação

**Play Games Services → Configuração e gestão → Tabelas de classificação → Criar tabela**.
Para todas: formato **Numérico**, casas decimais **0**, ordenação
**Maior é melhor**, proteção contra adulteração **ligada**. Anota o ID
gerado de cada uma.

| Chave interna | Nome | O que conta |
|---|---|---|
| `peixes_totais` | Peixes apanhados | Melhor total acumulado de peixes |
| `estrelas_totais` | Estrelas | Total de estrelas (máx. 90) |
| `niveis_completos` | Níveis completos | Níveis terminados (máx. 30) |
| `pontos_totais` | Pontos | Soma dos melhores pontos por nível |

## 5. Colar os IDs reais no código

São só dois ficheiros (ou manda-me os IDs e eu colo):

1. `java/android/app/src/main/res/values/strings.xml` —
   substituir `TODO_PLAY_GAMES_APP_ID` pelo ID numérico do projeto (passo 1.7).
2. `java/android/app/src/main/java/com/putzone/yangzen/android/PlayGamesBridge.java` —
   substituir cada `"TODO_<chave>"` pelo ID `CgkI...` correspondente,
   mantendo as chaves internas à esquerda. São 23 conquistas + 4 tabelas.

O manifesto já tem o meta-data `com.google.android.gms.games.APP_ID` a
apontar para a string, e o SDK já está nas dependências. Enquanto algum
ID for placeholder, o jogo funciona na mesma, só sem Play Games.

## 6. Contas de teste e publicação das conquistas

1. **Play Games Services → Configuração e gestão → Testadores** —
   adiciona o teu email Google (e o dos testadores do teste fechado).
   Sem isto, conquistas em rascunho não aparecem no jogo.
2. Gera um AAB novo (versão seguinte), lança em **teste interno**,
   atualiza no telemóvel e joga: o login é automático e silencioso;
   os botões **★ Conquistas** e **♛ Tabelas** do menu devem abrir os
   ecrãs reais do Play Games. Termina o nível 1 e confirma que
   "Primeiro salto" desbloqueia.
3. Quando estiver tudo certo, volta a **Conquistas** e **Tabelas** e
   **publica** cada uma (deixam de ser rascunho). A partir daí já não
   dá para apagar — só esconder.

## 7. Antes de ativar para todos

- **Política de privacidade**: a versão atualizada com a secção Play
  Games já está preparada localmente em
  `privacidade-my-zone/privacidade.html`; publica-a em
  https://putzone.github.io/my-zone/privacidade.html **antes** da
  versão com Play Games ativo chegar aos testadores.
- **Segurança dos dados** (Play Console → Conteúdo da app): com Play
  Games, a app passa a partilhar com a Google o ID do jogador e os
  resultados (conquistas/pontuações). Rever a declaração antes de
  produção.
- **Descrição da loja**: pode voltar a mencionar conquistas e tabelas
  do Play Games quando estiverem publicadas.

## Resumo do que falta fazer na consola

1. Criar projeto Play Games + 2 credenciais Android (SHA-1 upload e assinatura).
2. Criar 23 conquistas em rascunho com os ícones de `play-games/icones-conquistas/`.
3. Criar 4 tabelas em rascunho.
4. Adicionar contas de teste.
5. Enviar-me o ID do projeto + 27 IDs `CgkI...` (ou colar nos 2 ficheiros do passo 5).
6. Testar em teste interno, depois publicar conquistas/tabelas.
