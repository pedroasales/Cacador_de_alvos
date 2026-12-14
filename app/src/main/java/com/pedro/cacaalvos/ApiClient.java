package com.pedro.cacaalvos;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Consumo do WebService (POST e GET em JSON).
 * Todas as chamadas HTTP são registradas no Logcat com a tag "API".
 */
public class ApiClient {

    public static final String URL_API = "https://ferdinandizdoom.com/trabalho_final/api/jogadas.php";
    public static final String GRUPO = "cacador-alvos-pedro";
    private static final String TAG = "API";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Callback<T> {
        void onSucesso(T resultado);

        void onErro(String mensagem);
    }

    /** POST: registra uma partida. */
    public static void registrarPartida(String jogador, String data, int pontuacao, int duracao,
                                        boolean novoRecorde, Callback<String> cb) {
        EXECUTOR.execute(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("jogador", jogador);
                json.put("grupo", GRUPO);
                json.put("data", data);
                json.put("pontuacao", pontuacao);
                json.put("duracao", duracao);
                json.put("novo_recorde", novoRecorde);
                Log.d(TAG, "POST " + URL_API + " | enviado: " + json);

                HttpURLConnection con = (HttpURLConnection) new URL(URL_API).openConnection();
                con.setRequestMethod("POST");
                con.setConnectTimeout(8000);
                con.setReadTimeout(8000);
                con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                con.setDoOutput(true);
                try (OutputStream os = con.getOutputStream()) {
                    os.write(json.toString().getBytes("UTF-8"));
                }

                final int codigo = con.getResponseCode();
                final String corpo = ler(codigo >= 400 ? con.getErrorStream() : con.getInputStream());
                con.disconnect();
                Log.d(TAG, "POST | HTTP " + codigo + " | recebido: " + corpo);

                if (codigo >= 200 && codigo < 300) {
                    MAIN.post(() -> cb.onSucesso(corpo));
                } else {
                    MAIN.post(() -> cb.onErro("HTTP " + codigo));
                }
            } catch (Exception e) {
                Log.e(TAG, "POST falhou", e);
                MAIN.post(() -> cb.onErro(String.valueOf(e.getMessage())));
            }
        });
    }

    /** GET: consulta as partidas do grupo do jogo (mais recentes primeiro). */
    public static void consultarPartidas(Callback<List<Jogada>> cb) {
        EXECUTOR.execute(() -> {
            try {
                String endereco = URL_API + "?grupo=" + URLEncoder.encode(GRUPO, "UTF-8") + "&limite=100";
                Log.d(TAG, "GET " + endereco);

                HttpURLConnection con = (HttpURLConnection) new URL(endereco).openConnection();
                con.setRequestMethod("GET");
                con.setConnectTimeout(8000);
                con.setReadTimeout(8000);

                final int codigo = con.getResponseCode();
                final String corpo = ler(codigo >= 400 ? con.getErrorStream() : con.getInputStream());
                con.disconnect();
                Log.d(TAG, "GET | HTTP " + codigo + " | recebido: " + corpo);

                if (codigo < 200 || codigo >= 300) {
                    throw new IOException("HTTP " + codigo);
                }

                JSONObject obj = new JSONObject(corpo);
                JSONArray arr = obj.optJSONArray("jogadas");
                final List<Jogada> lista = new ArrayList<>();
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        lista.add(new Jogada(o.optInt("id"), o.optString("jogador"),
                                o.optString("data"), o.optInt("pontuacao"), o.optInt("duracao")));
                    }
                }
                MAIN.post(() -> cb.onSucesso(lista));
            } catch (Exception e) {
                Log.e(TAG, "GET falhou", e);
                MAIN.post(() -> cb.onErro(String.valueOf(e.getMessage())));
            }
        });
    }

    private static String ler(InputStream in) throws IOException {
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
            String linha;
            while ((linha = br.readLine()) != null) sb.append(linha);
        }
        return sb.toString();
    }
}
