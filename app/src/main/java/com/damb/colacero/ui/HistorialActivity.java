package com.damb.colacero.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.TurnoHistorial;
import com.damb.colacero.util.HistorialManager;

import java.util.List;

public class HistorialActivity extends AppCompatActivity {
    private RecyclerView rvHistorial;
    private TextView tvHistorialVacio;
    private HistorialManager historialManager;
    private ImageButton btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);
        btnVolver = findViewById(R.id.btnVolverHistorial);
        btnVolver.setOnClickListener(v -> finish());

        rvHistorial = findViewById(R.id.rvHistorial);
        tvHistorialVacio = findViewById(R.id.tvHistorialVacio);
        
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));

        historialManager = new HistorialManager(this);
        cargarHistorial();
    }

    private void cargarHistorial() {
        List<TurnoHistorial> turnos = historialManager.obtenerHistorialCompleto();
        if (turnos.isEmpty()) {
            rvHistorial.setVisibility(View.GONE);
            tvHistorialVacio.setVisibility(View.VISIBLE);
        } else {
            rvHistorial.setVisibility(View.VISIBLE);
            tvHistorialVacio.setVisibility(View.GONE);
            HistorialAdapter adapter = new HistorialAdapter(turnos);
            rvHistorial.setAdapter(adapter);
        }
    }
}
