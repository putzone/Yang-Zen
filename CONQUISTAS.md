# Yang Zen — Conquistas e tabelas do Google Play Games

Lista preparada a 2026-12-30 para criar na Play Console
(Grow users → Play Games Services → Setup and management → Achievements /
Leaderboards).

Notas de implementação:
- Os **IDs sugeridos** abaixo são chaves internas nossas. Ao criar cada
  conquista/tabela, a Play Console gera o ID real (ex.: `CgkI...`); é esse
  ID que vai no código, mapeado a partir da chave interna.
- **Pontos (XP)** são os pontos de experiência do Play Games atribuídos
  ao desbloquear. Valores modestos e crescentes: conquistas cedo valem
  pouco, as de fim de bloco/jogo valem mais.
- Criar tudo como **rascunho** primeiro: conquistas publicadas não podem
  ser apagadas.
- Cada conquista precisa de ícone próprio (512×512) na Play Console;
  pode reutilizar-se a arte dos cenários/patinhas com variação de cor.
- Tipos: **normal** (desbloqueia de uma vez) ou **incremental** (passos
  acumulados, ex.: apanhar 100 peixes no total).

## Conquistas — progresso nos níveis

| ID sugerido | Nome | Descrição (pt-PT) | Desbloqueio | Pontos |
|---|---|---|---|---|
| `primeiro_salto` | Primeiro salto | Termina o nível 1. | Completar o nível 1 | 5 |
| `patinhas_no_jardim` | Patinhas no jardim | Termina os 5 primeiros níveis. | Completar o nível 5 | 10 |
| `bloco_1_completo` | Primeiro bloco completo | Termina os níveis 1 a 10 e revela o bloco seguinte. | Completar o nível 10 | 25 |
| `meio_caminho` | Meio caminho andado | Termina o nível 15. | Completar o nível 15 | 15 |
| `bloco_2_completo` | Segundo bloco completo | Termina os níveis 11 a 20 e revela o bloco final. | Completar o nível 20 | 50 |
| `quase_la` | Quase lá, Yang | Termina o nível 25. | Completar o nível 25 | 25 |
| `yang_zen_completo` | Yang Zen | Termina os 30 níveis. A Yang chegou a casa! | Completar o nível 30 | 100 |

## Conquistas — peixes

| ID sugerido | Nome | Descrição (pt-PT) | Desbloqueio | Pontos |
|---|---|---|---|---|
| `primeiro_peixe` | Primeiro peixe | Apanha o teu primeiro peixe. | Apanhar 1 peixe (incremental, 1 passo) | 5 |
| `cem_peixes` | Cem peixes | Apanha 100 peixes no total. | 100 peixes acumulados (incremental) | 15 |
| `quinhentos_peixes` | Banquete de peixes | Apanha 500 peixes no total. | 500 peixes acumulados (incremental) | 40 |
| `mil_peixes` | Mil peixes | Apanha 1000 peixes no total. | 1000 peixes acumulados (incremental) | 75 |
| `nivel_limpo` | Nível limpo | Apanha todos os peixes de um nível. | 100% dos peixes num nível | 20 |
| `bloco_limpo` | Bloco limpo | Apanha todos os peixes dos 10 níveis de um bloco. | 100% dos peixes num bloco completo | 60 |

## Conquistas — estrelas e mestria

| ID sugerido | Nome | Descrição (pt-PT) | Desbloqueio | Pontos |
|---|---|---|---|---|
| `tres_estrelas` | Três estrelas | Termina um nível com 3 estrelas. | 3 estrelas num nível | 10 |
| `dez_vezes_tres` | Brilho constante | Termina 10 níveis com 3 estrelas. | 3 estrelas em 10 níveis (incremental) | 40 |
| `bloco_perfeito` | Bloco perfeito | Termina os 10 níveis de um bloco com 3 estrelas. | 3 estrelas em todo um bloco | 75 |
| `tudo_perfeito` | Zen perfeito | Termina os 30 níveis com 3 estrelas. | 3 estrelas em todos os níveis | 150 |

## Conquistas — estilo e desafios

| ID sugerido | Nome | Descrição (pt-PT) | Desbloqueio | Pontos |
|---|---|---|---|---|
| `salta_caes` | Salta-cães | Salta em cima de 25 cães no total. | 25 cães pisados (incremental) | 15 |
| `sem_molhar` | Sem molhar as patinhas | Termina um nível sem cair em nenhuma poça. | Nível completo sem dano de poça | 15 |
| `intacta` | Intacta | Termina um nível sem perder nenhuma vida. | Nível completo sem dano | 20 |
| `sete_vidas` | Sete vidas | Recupera uma vida com um novelo de lã. | Apanhar um novelo de vida extra | 5 |
| `mola_zen` | Mola zen | Usa almofadas de salto 50 vezes. | 50 saltos de almofada (incremental) | 10 |
| `regresso` | De volta ao jardim | Volta a jogar num dia diferente do primeiro. | Jogar em 2 dias distintos | 5 |

Total: **23 conquistas**, 875 pontos. Cobrem a primeira hora (primeiro
peixe, primeiro salto, sete vidas), o meio do jogo (blocos, peixes,
estrelas) e o fim (30 níveis, zen perfeito), sem exigir compras nem
repetição excessiva.

## Tabelas de classificação (leaderboards)

Formato sugerido para todas: numérico, sem casas decimais, maior é
melhor, proteção contra adulteração ligada.

| ID sugerido | Nome | O que conta | Quando enviar |
|---|---|---|---|
| `peixes_totais` | Peixes apanhados | Melhor total acumulado de peixes (soma dos melhores resultados por nível) | No fim de cada nível, se o total melhorar |
| `estrelas_totais` | Estrelas | Total de estrelas (máx. 90 = 30 níveis × 3) | No fim de cada nível, se o total melhorar |
| `niveis_completos` | Níveis completos | Número de níveis terminados (máx. 30) | Ao completar um nível novo |
| `pontos_totais` | Pontos | Soma dos melhores pontos por nível | No fim de cada nível, se o total melhorar |

Notas:
- Enviar sempre o **melhor valor acumulado**, não o resultado isolado do
  nível, para a tabela refletir progresso e não sorte numa tentativa.
- Se um dia houver modo cronometrado, acrescentar tabela de tempos por
  bloco; para já não faz sentido, o jogo não mede tempo.
- As tabelas só fazem sentido com login Play Games; jogar sem login deve
  continuar possível, com progresso local guardado na mesma.
