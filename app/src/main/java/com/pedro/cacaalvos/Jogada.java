package com.pedro.cacaalvos;

/** Uma partida retornada pelo WebService. */
public class Jogada {
    public final int id;
    public final String jogador;
    public final String data;
    public final int pontuacao;
    public final int duracao;

    public Jogada(int id, String jogador, String data, int pontuacao, int duracao) {
        this.id = id;
        this.jogador = jogador;
        this.data = data;
        this.pontuacao = pontuacao;
        this.duracao = duracao;
    }
}
