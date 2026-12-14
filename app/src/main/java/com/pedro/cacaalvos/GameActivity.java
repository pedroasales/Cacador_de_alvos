package com.pedro.cacaalvos;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/**
 * Jogo: alvos verdes (+10) e bombas vermelhas (-15) aparecem em posições aleatórias.
 * A partida dura 30 segundos e a dificuldade aumenta com a pontuação.
 */
public class GameActivity extends AppCompatActivity {

    private static final int DURACAO = 30;

    private FrameLayout areaJogo;
    private TextView tvTempo, tvPontos;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private int pontos, tempo;
    private boolean ativo;
    private long inicio;

    private final Runnable relogio = new Runnable() {
        @Override
        public void run() {
            if (!ativo) return;
            tempo--;
            atualizarPlacar();
            if (tempo <= 0) {
                encerrar();
            } else {
                handler.postDelayed(this, 1000);
            }
        }
    };

    private final Runnable gerador = new Runnable() {
        @Override
        public void run() {
            if (!ativo) return;
            criarAlvo();
            // quanto maior a pontuação, mais rápido aparecem os alvos
            handler.postDelayed(this, Math.max(400, 900 - pontos * 3));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        areaJogo = findViewById(R.id.areaJogo);
        tvTempo = findViewById(R.id.tvTempo);
        tvPontos = findViewById(R.id.tvPontos);

        // espera a área de jogo ser medida antes de começar
        areaJogo.post(this::iniciar);
    }

    private void iniciar() {
        pontos = 0;
        tempo = DURACAO;
        ativo = true;
        inicio = SystemClock.elapsedRealtime();
        areaJogo.removeAllViews();
        atualizarPlacar();
        handler.postDelayed(relogio, 1000);
        handler.post(gerador);
    }

    private void atualizarPlacar() {
        tvTempo.setText("⏱ " + tempo + "s");
        tvPontos.setText("Pontos: " + pontos);
    }

    private void criarAlvo() {
        final boolean bomba = random.nextInt(100) < 25;
        int tam = (int) (64 * getResources().getDisplayMetrics().density);
        int largura = areaJogo.getWidth() - tam;
        int altura = areaJogo.getHeight() - tam;
        if (largura <= 0 || altura <= 0) return;

        final TextView alvo = new TextView(this);
        alvo.setText(bomba ? "💣" : "🎯");
        alvo.setTextSize(24);
        alvo.setTextColor(0xFFFFFFFF);
        alvo.setGravity(Gravity.CENTER);
        alvo.setBackgroundResource(bomba ? R.drawable.bg_bomba : R.drawable.bg_alvo);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(tam, tam);
        lp.leftMargin = random.nextInt(largura);
        lp.topMargin = random.nextInt(altura);
        areaJogo.addView(alvo, lp);

        alvo.setOnClickListener(v -> {
            if (!ativo) return;
            alvo.setOnClickListener(null);
            pontos = Math.max(0, pontos + (bomba ? -15 : 10));
            atualizarPlacar();
            // feedback visual: mostra +10 / -15 e o alvo some com animação
            alvo.setText(bomba ? "-15" : "+10");
            alvo.animate().scaleX(1.6f).scaleY(1.6f).alpha(0f).setDuration(350)
                    .withEndAction(() -> areaJogo.removeView(alvo)).start();
        });

        // o alvo desaparece sozinho; o tempo de vida diminui com a pontuação
        handler.postDelayed(() -> areaJogo.removeView(alvo), Math.max(700, 1600 - pontos * 4));
    }

    private void encerrar() {
        ativo = false;
        handler.removeCallbacksAndMessages(null);
        areaJogo.removeAllViews();

        final int duracao = (int) Math.min(DURACAO, (SystemClock.elapsedRealtime() - inicio) / 1000);
        final boolean novoRecorde = pontos > Prefs.getRecorde(this);
        if (novoRecorde) Prefs.setRecorde(this, pontos);

        String data = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        final android.content.Context app = getApplicationContext();
        ApiClient.registrarPartida(Prefs.getApelido(this), data, pontos, duracao, novoRecorde,
                new ApiClient.Callback<String>() {
                    @Override
                    public void onSucesso(String resultado) {
                        Toast.makeText(app, "Partida registrada no WebService", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onErro(String mensagem) {
                        Toast.makeText(app, "Sem conexão com o WebService. Recorde salvo apenas no aparelho.",
                                Toast.LENGTH_LONG).show();
                    }
                });

        if (isFinishing() || isDestroyed()) return;
        String msg = "Pontuação final: " + pontos + (novoRecorde ? "\n🏆 Novo recorde!" : "");
        new AlertDialog.Builder(this)
                .setTitle("Fim da partida")
                .setMessage(msg)
                .setCancelable(false)
                .setPositiveButton("Jogar novamente", (d, w) -> iniciar())
                .setNegativeButton("Tela inicial", (d, w) -> finish())
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ativo = false;
        handler.removeCallbacksAndMessages(null);
    }
}
