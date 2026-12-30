/**
 * Yang Zen — ponte para o Google Play Games (conquistas e tabelas).
 *
 * Estado: PREPARADO, ainda sem plugin nativo ligado. A app joga-se sem
 * login; o Play Games é opcional e nunca bloqueia o jogo.
 *
 * Para ligar de verdade (ver ../../PLANO.md, Fases 1 e 3):
 * 1. Criar o projeto de jogo e as conquistas/tabelas na Play Console e
 *    mapear os IDs reais em play-games-config.js.
 * 2. Instalar um plugin Capacitor de Play Games da comunidade (ou ponte
 *    própria em Kotlin com Play Games Services v2) e registar as
 *    credenciais SHA-1 (debug, upload e assinatura da app).
 * 3. Substituir as implementações abaixo pelas chamadas ao plugin.
 *
 * Até lá, cada função regista a intenção na consola e resolve sem erro,
 * para o jogo poder chamar isto já nos sítios certos.
 */
import { PLAY_GAMES, playGamesConfigured } from "./play-games-config.js";

let signedIn = false;

function log(action, detail) {
  console.info(`[PlayGames] ${action}`, detail ?? "");
}

export async function signIn() {
  if (!playGamesConfigured()) {
    log("signIn ignorado: IDs ainda placeholder");
    return false;
  }
  // TODO(plugin): login automático Play Games v2.
  signedIn = false;
  return signedIn;
}

export function isSignedIn() {
  return signedIn;
}

/** Desbloqueia uma conquista normal pela chave interna. */
export async function unlockAchievement(key) {
  const achievement = PLAY_GAMES.achievements[key];
  if (!achievement) return log("conquista desconhecida", key);
  if (!signedIn) return log("unlock adiado (sem login)", key);
  // TODO(plugin): achievements.unlock({ achievementId: achievement.id })
  log("unlock", key);
}

/** Avança uma conquista incremental em `steps` passos. */
export async function incrementAchievement(key, steps = 1) {
  const achievement = PLAY_GAMES.achievements[key];
  if (!achievement) return log("conquista desconhecida", key);
  if (!signedIn) return log("increment adiado (sem login)", key);
  // TODO(plugin): achievements.increment({ achievementId: achievement.id, steps })
  log("increment", { key, steps });
}

/** Envia o melhor valor acumulado para uma tabela. */
export async function submitScore(key, score) {
  const leaderboard = PLAY_GAMES.leaderboards[key];
  if (!leaderboard) return log("tabela desconhecida", key);
  if (!signedIn) return log("submitScore adiado (sem login)", { key, score });
  // TODO(plugin): leaderboards.submitScore({ leaderboardId: leaderboard.id, score })
  log("submitScore", { key, score });
}

/** Abre o ecrã nativo de conquistas / tabelas a partir do menu. */
export async function showAchievements() {
  if (!signedIn) return log("showAchievements ignorado (sem login)");
  // TODO(plugin): achievements.show()
}

export async function showLeaderboards() {
  if (!signedIn) return log("showLeaderboards ignorado (sem login)");
  // TODO(plugin): leaderboards.show()
}
