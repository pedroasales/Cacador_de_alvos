package com.pedro.cacaalvos;

import android.content.Context;
import android.content.SharedPreferences;

/** Acesso ao SharedPreferences (recorde e apelido do jogador). */
public class Prefs {
    private static final String ARQUIVO = "cacador_prefs";
    private static final String CHAVE_RECORDE = "recorde";
    private static final String CHAVE_APELIDO = "apelido";

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public static int getRecorde(Context c) {
        return sp(c).getInt(CHAVE_RECORDE, 0);
    }

    public static void setRecorde(Context c, int pontos) {
        sp(c).edit().putInt(CHAVE_RECORDE, pontos).apply();
    }

    public static String getApelido(Context c) {
        return sp(c).getString(CHAVE_APELIDO, "");
    }

    public static void setApelido(Context c, String apelido) {
        sp(c).edit().putString(CHAVE_APELIDO, apelido).apply();
    }
}
