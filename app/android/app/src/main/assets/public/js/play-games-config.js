/**
 * Yang Zen — configuração do Google Play Games.
 *
 * As chaves internas (ex.: "primeiro_salto") vêm de ../CONQUISTAS.md.
 * Os valores são PLACEHOLDERS: depois de criar as conquistas e tabelas
 * na Play Console (Grow users → Play Games Services), substituir cada
 * "TODO_..." pelo ID real gerado pela consola (ex.: "CgkI...").
 * Conquistas publicadas não se apagam: criar como rascunho e rever.
 */
export const PLAY_GAMES = {
  // TODO: ID numérico do projeto de jogo na Play Console (app_id do
  // Play Games). Vai também em android/app/src/main/res/values/strings.xml
  // como "game_services_project_id" quando existir.
  projectId: "TODO_PROJECT_ID",

  achievements: {
    // Progresso nos níveis
    primeiro_salto:      { id: "TODO_primeiro_salto",      points: 5,   type: "normal" },
    patinhas_no_jardim:  { id: "TODO_patinhas_no_jardim",  points: 10,  type: "normal" },
    bloco_1_completo:    { id: "TODO_bloco_1_completo",    points: 25,  type: "normal" },
    meio_caminho:        { id: "TODO_meio_caminho",        points: 15,  type: "normal" },
    bloco_2_completo:    { id: "TODO_bloco_2_completo",    points: 50,  type: "normal" },
    quase_la:            { id: "TODO_quase_la",            points: 25,  type: "normal" },
    yang_zen_completo:   { id: "TODO_yang_zen_completo",   points: 100, type: "normal" },
    // Peixes
    primeiro_peixe:      { id: "TODO_primeiro_peixe",      points: 5,   type: "incremental", steps: 1 },
    cem_peixes:          { id: "TODO_cem_peixes",          points: 15,  type: "incremental", steps: 100 },
    quinhentos_peixes:   { id: "TODO_quinhentos_peixes",   points: 40,  type: "incremental", steps: 500 },
    mil_peixes:          { id: "TODO_mil_peixes",          points: 75,  type: "incremental", steps: 1000 },
    nivel_limpo:         { id: "TODO_nivel_limpo",         points: 20,  type: "normal" },
    bloco_limpo:         { id: "TODO_bloco_limpo",         points: 60,  type: "normal" },
    // Estrelas e mestria
    tres_estrelas:       { id: "TODO_tres_estrelas",       points: 10,  type: "normal" },
    dez_vezes_tres:      { id: "TODO_dez_vezes_tres",      points: 40,  type: "incremental", steps: 10 },
    bloco_perfeito:      { id: "TODO_bloco_perfeito",      points: 75,  type: "normal" },
    tudo_perfeito:       { id: "TODO_tudo_perfeito",       points: 150, type: "normal" },
    // Estilo e desafios
    salta_caes:          { id: "TODO_salta_caes",          points: 15,  type: "incremental", steps: 25 },
    sem_molhar:          { id: "TODO_sem_molhar",          points: 15,  type: "normal" },
    intacta:             { id: "TODO_intacta",             points: 20,  type: "normal" },
    sete_vidas:          { id: "TODO_sete_vidas",          points: 5,   type: "normal" },
    mola_zen:            { id: "TODO_mola_zen",            points: 10,  type: "incremental", steps: 50 },
    regresso:            { id: "TODO_regresso",            points: 5,   type: "normal" }
  },

  leaderboards: {
    peixes_totais:    { id: "TODO_peixes_totais" },    // melhor total acumulado de peixes
    estrelas_totais:  { id: "TODO_estrelas_totais" },  // total de estrelas (máx. 90)
    niveis_completos: { id: "TODO_niveis_completos" }, // níveis terminados (máx. 30)
    pontos_totais:    { id: "TODO_pontos_totais" }     // soma dos melhores pontos por nível
  }
};

/** true quando todos os IDs reais já foram mapeados da Play Console. */
export function playGamesConfigured() {
  if (PLAY_GAMES.projectId.startsWith("TODO_")) return false;
  const all = [
    ...Object.values(PLAY_GAMES.achievements),
    ...Object.values(PLAY_GAMES.leaderboards)
  ];
  return all.every((entry) => !entry.id.startsWith("TODO_"));
}
