# Yang Zen — O que falta e de quem depende

Preparado a 2026-12-30. Nada foi publicado, nenhuma conta foi acedida,
nenhum dinheiro foi gasto.

## Precisa do Alexandre (decisões e contas)

1. **Nome e package id confirmados a 2026-12-30**: «Yang Zen» e `com.putzone.yangzen`.
   O package id fica definitivo após a primeira publicação.
2. **Modelo confirmado a 2026-12-30**: app gratuita e sem anúncios; compras na app por confirmar
   (assumido em todo o pacote). Se mudar, mudam declarações e políticas.
3. **Email de contacto público** para a ficha da loja e suporte.
4. **Política de privacidade**: decidir onde fica alojada (sugestão: uma
   página simples no site PutZone/my-zone) e aprovar o texto.
5. **Público-alvo**: geral ou dirigido a crianças? (Crianças implica
   políticas de Famílias da Google.)
6. **Recrutar 12+ testadores** (ideal 15–20) com Android/conta Google,
   dispostos a aceitar o teste fechado e a ficar opted-in 14 dias
   seguidos. É o requisito que mais tempo demora — começar cedo.
7. **Palavra-passe da chave de upload**: definida e guardada pelo
   Alexandre, com cópia de segurança. Nunca partilhar em chat nem guardar
   no Git.
8. **Ações na Play Console** (conta dele): criar a app, aceitar o Play
   App Signing no primeiro upload, configurar o Play Games Services e o
   consentimento OAuth, preencher declarações, convidar testadores,
   pedir acesso a produção e publicar. Pode ser guiado passo a passo,
   mas os cliques e logins são dele.
9. **Confirmar na Play Console** se a conta está sujeita ao teste fechado
   de 12 testadores/14 dias (contas pessoais criadas depois de
   13-11-2023 estão; a dele é recente, por isso assume-se que sim).

## Pode ser feito sem o Alexandre (com autorização dele para cada passo)

1. Exportar o jogo para versão web autónoma (offline, progresso local).
2. Criar o projeto Capacitor com `com.putzone.yangzen`, orientação
   horizontal, ecrã inteiro, ícone e splash.
3. Integrar o Play Games no código (login, conquistas, tabelas) com os
   IDs internos de `CONQUISTAS.md`, prontos a mapear para os IDs reais.
4. Compilar AABs de teste e, com a chave de upload dele, o AAB assinado.
5. Produzir ícone 512×512, gráfico 1024×500 e capturas de ecrã.
6. Escrever a política de privacidade e as notas de versão em pt-PT.
7. Preparar listas de verificação para cada fase da Play Console e guiar
   o Alexandre durante os passos na conta dele.
8. Testar no telemóvel emparelhado e corrigir problemas encontrados.

## Ordem sugerida a partir daqui

1. Alexandre confirma os pontos 1–5 acima e começa a recrutar testadores.
2. Empacotar com Capacitor e testar localmente (sem contas).
3. Sessão guiada na Play Console: criar app + primeiro upload interno +
   Play Games.
4. Teste fechado de 14 dias com 12+ testadores.
5. Pedido de acesso a produção e publicação.
