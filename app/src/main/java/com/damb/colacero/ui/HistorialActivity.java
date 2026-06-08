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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.dto.TurnoResponse;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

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

    @Override
    protected void onResume() {
        super.onResume();
        sincronizarHistorialServidor();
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

    private void sincronizarHistorialServidor() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        ColaCeroApiService api = RetrofitClient.getInstance().getApiService();
        api.getHistorialUsuario(user.getUid()).enqueue(new Callback<List<TurnoResponse>>() {
            @Override
            public void onResponse(Call<List<TurnoResponse>> call, Response<List<TurnoResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.ArrayList<TurnoHistorial> listaHistorial = new java.util.ArrayList<>();
                    for (TurnoResponse tr : response.body()) {
                        String fechaFormateada = formatFecha(tr.getHoraInicio());
                        TurnoHistorial th = new TurnoHistorial(
                            tr.getIdSucursal(),
                            tr.getSucursal(),
                            tr.getTramite(),
                            fechaFormateada,
                            tr.getNumeroTurno(),
                            tr.getEstado(),
                            tr.getLogoUrl()
                        );
                        listaHistorial.add(th);
                    }
                    historialManager.guardarHistorialCompleto(listaHistorial);
                    cargarHistorial();
                }
            }

            @Override
            public void onFailure(Call<List<TurnoResponse>> call, Throwable t) {
                // Silencioso
            }
        });
    }

    private String formatFecha(String rawDate) {
        if (rawDate == null || rawDate.isEmpty()) return "";
        try {
            java.text.SimpleDateFormat parser;
            if (rawDate.contains("T")) {
                if (rawDate.contains("Z")) {
                    parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.ROOT);
                } else if (rawDate.contains(".")) {
                    parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", java.util.Locale.ROOT);
                } else {
                    parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.ROOT);
                }
            } else {
                parser = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ROOT);
            }
            java.util.Date parsed = parser.parse(rawDate);
            java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.ROOT);
            return formatter.format(parsed);
        } catch (Exception e) {
            return rawDate;
        }
    }
}
