package com.pedro.cacaalvos;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Histórico de Jogadas: 10 mais recentes e Top 10, alimentados pelo GET do WebService. */
public class HistoricoActivity extends AppCompatActivity {

    private final JogadaAdapter adapter = new JogadaAdapter();
    private List<Jogada> todas = new ArrayList<>();
    private ProgressBar progress;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);

        progress = findViewById(R.id.progress);
        tvStatus = findViewById(R.id.tvStatus);
        RecyclerView rv = findViewById(R.id.rvJogadas);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        findViewById(R.id.btnRecentes).setOnClickListener(v -> mostrarRecentes());
        findViewById(R.id.btnTop).setOnClickListener(v -> mostrarTop());
        findViewById(R.id.btnAtualizar).setOnClickListener(v -> carregar());

        carregar();
    }

    private void carregar() {
        progress.setVisibility(View.VISIBLE);
        tvStatus.setVisibility(View.GONE);
        adapter.setDados(new ArrayList<>());

        ApiClient.consultarPartidas(new ApiClient.Callback<List<Jogada>>() {
            @Override
            public void onSucesso(List<Jogada> resultado) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                todas = resultado;
                if (todas.isEmpty()) {
                    tvStatus.setText("Nenhuma partida registrada ainda.");
                    tvStatus.setVisibility(View.VISIBLE);
                } else {
                    mostrarRecentes();
                }
            }

            @Override
            public void onErro(String mensagem) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                tvStatus.setText("Falha ao consultar o histórico: " + mensagem);
                tvStatus.setVisibility(View.VISIBLE);
            }
        });
    }

    private void mostrarRecentes() {
        List<Jogada> lista = new ArrayList<>(todas);
        Collections.sort(lista, (a, b) -> b.id - a.id); // id maior = mais recente
        adapter.setDados(new ArrayList<>(lista.subList(0, Math.min(10, lista.size()))));
    }

    private void mostrarTop() {
        List<Jogada> lista = new ArrayList<>(todas);
        Collections.sort(lista, (a, b) -> b.pontuacao - a.pontuacao);
        adapter.setDados(new ArrayList<>(lista.subList(0, Math.min(10, lista.size()))));
    }
}
