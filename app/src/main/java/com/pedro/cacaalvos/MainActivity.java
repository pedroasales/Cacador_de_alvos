package com.pedro.cacaalvos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvRecorde;
    private EditText etApelido;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvRecorde = findViewById(R.id.tvRecorde);
        etApelido = findViewById(R.id.etApelido);
        Button btnJogar = findViewById(R.id.btnJogar);
        Button btnHistorico = findViewById(R.id.btnHistorico);

        etApelido.setText(Prefs.getApelido(this));

        btnJogar.setOnClickListener(v -> {
            String apelido = etApelido.getText().toString().trim();
            if (apelido.isEmpty()) apelido = "Jogador";
            Prefs.setApelido(this, apelido);
            startActivity(new Intent(this, GameActivity.class));
        });

        btnHistorico.setOnClickListener(v ->
                startActivity(new Intent(this, HistoricoActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvRecorde.setText("🏆 Recorde: " + Prefs.getRecorde(this));
    }
}
