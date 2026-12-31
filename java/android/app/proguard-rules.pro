# Regras R8 do Yang Zen.
# O jogo não usa reflexão própria; o Play Games traz as suas regras
# na biblioteca. Estas são apenas proteções mínimas e seguras.

# Manter nomes das classes do núcleo (facilita ler relatórios de falhas;
# o custo em tamanho é pequeno num jogo deste tamanho).
-keep class com.putzone.yangzen.core.** { *; }
-keep class com.putzone.yangzen.android.MainActivity { *; }

# Play Games Services: não ofuscar as classes da Google.
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
