package com.pedro.cacaalvos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class JogadaAdapter extends RecyclerView.Adapter<JogadaAdapter.VH> {

    private static final int[] CORES = {0xFFFFD54F, 0xFFE0E0E0, 0xFFFFAB91}; // ouro, prata, bronze
    private static final String[] MEDALHAS = {"🥇 ", "🥈 ", "🥉 "};

    private List<Jogada> dados = new ArrayList<>();
    private int[] ranking = new int[0]; // 0,1,2 = três maiores pontuações; -1 = sem destaque

    public void setDados(final List<Jogada> novos) {
        dados = novos;
        ranking = new int[novos.size()];
        Arrays.fill(ranking, -1);

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < novos.size(); i++) indices.add(i);
        Collections.sort(indices, (a, b) -> novos.get(b).pontuacao - novos.get(a).pontuacao);
        for (int r = 0; r < Math.min(3, indices.size()); r++) ranking[indices.get(r)] = r;

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_jogada, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Jogada j = dados.get(position);
        int r = ranking[position];
        h.tvPosicao.setText((position + 1) + "º");
        h.tvJogador.setText((r >= 0 ? MEDALHAS[r] : "") + j.jogador);
        h.tvData.setText(formatarData(j.data) + " • " + j.duracao + "s");
        h.tvPontos.setText(j.pontuacao + " pts");
        h.itemView.setBackgroundColor(r >= 0 ? CORES[r] : 0xFFFFFFFF);
    }

    @Override
    public int getItemCount() {
        return dados.size();
    }

    private String formatarData(String data) {
        // "2026-12-09" -> "09/12/2026"
        if (data != null && data.length() >= 10 && data.charAt(4) == '-') {
            return data.substring(8, 10) + "/" + data.substring(5, 7) + "/" + data.substring(0, 4);
        }
        return data == null ? "" : data;
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvPosicao, tvJogador, tvData, tvPontos;

        VH(@NonNull View v) {
            super(v);
            tvPosicao = v.findViewById(R.id.tvPosicao);
            tvJogador = v.findViewById(R.id.tvJogador);
            tvData = v.findViewById(R.id.tvData);
            tvPontos = v.findViewById(R.id.tvPontos);
        }
    }
}
