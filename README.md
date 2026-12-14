# 🎯 Caçador de Alvos

Jogo Android desenvolvido em **Java + XML** (Android Studio) para o Trabalho Final de Desenvolvimento de Aplicações para Dispositivos Móveis, com integração a um **WebService** (JSON) para registrar e consultar partidas.

**Autor:** Pedro Almeida Sales de Andrade

## Regras do jogo

- Cada partida dura **30 segundos**.
- Alvos verdes (🎯) aparecem em posições aleatórias: tocar neles dá **+10 pontos**.
- Bombas vermelhas (💣) também aparecem (25% de chance): tocar nelas tira **15 pontos** (a pontuação nunca fica negativa).
- Os alvos somem sozinhos depois de um tempo. Quanto maior a pontuação, **mais rápido** eles aparecem e **menos tempo** ficam na tela (dificuldade progressiva).
- Ao fim do tempo, um alerta mostra a pontuação final e permite **jogar novamente** ou **voltar à tela inicial**.

## Funcionalidades

| Requisito | Onde está |
|---|---|
| Tela inicial (nome, nova partida, histórico, recorde) | `MainActivity` / `activity_main.xml` |
| Mecânica, pontuação em tempo real, tempo limite, feedback visual | `GameActivity` / `activity_game.xml` |
| Recorde local com `SharedPreferences` (persiste após fechar o app) | `Prefs.java` |
| `AlertDialog` de fim de partida (jogar novamente / tela inicial) | `GameActivity.encerrar()` |
| POST e GET em JSON | `ApiClient.java` |
| Histórico com `RecyclerView` (10 recentes, Top 10, destaque do top 3, mensagens de vazio/erro) | `HistoricoActivity`, `JogadaAdapter`, `item_jogada.xml` |
| Funciona sem internet (recorde local preservado) | `GameActivity.encerrar()` |

## Integração com o WebService

URL base: `https://ferdinandizdoom.com/trabalho_final/api/jogadas.php`
O campo opcional `grupo` usado pelo jogo é `cacador-alvos-pedro`, para filtrar apenas as partidas deste app.

### POST – registrar partida (ao fim de cada partida)

Cabeçalho: `Content-Type: application/json`

```json
{
  "jogador": "Pedro",
  "grupo": "cacador-alvos-pedro",
  "data": "2026-12-09",
  "pontuacao": 150,
  "duracao": 30,
  "novo_recorde": true
}
```

### GET – consultar partidas (tela Histórico)

`GET .../jogadas.php?grupo=cacador-alvos-pedro&limite=100`

```json
{
  "sucesso": true,
  "jogadas": [
    {"id": 1, "jogador": "Pedro", "grupo": "cacador-alvos-pedro", "data": "2026-12-09", "pontuacao": 150, "duracao": 30}
  ]
}
```

O app ordena o resultado: as **10 mais recentes** (maior `id`) e o **Top 10** (maior `pontuacao`). As três maiores pontuações da lista exibida ficam destacadas (ouro, prata, bronze). Se não houver registros ou a consulta falhar, uma mensagem é exibida.

### Como ver as chamadas HTTP

No Android Studio, abra o **Logcat** e filtre por `API`. Cada chamada registra o método, a URL, o JSON enviado, o código HTTP e o JSON recebido.

## Como executar

1. Abra a pasta do projeto no Android Studio (File > Open) e aguarde o Gradle sincronizar.
2. Execute em um emulador ou celular (Android 7.0+ / API 24).
3. Para gerar o APK: Build > Build Bundle(s) / APK(s) > Build APK(s).

## Tecnologias

Android Studio, Java, layouts XML, SharedPreferences, AlertDialog, RecyclerView, HttpURLConnection e org.json (sem Kotlin e sem Compose).
