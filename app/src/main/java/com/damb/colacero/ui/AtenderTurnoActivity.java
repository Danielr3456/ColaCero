package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.damb.colacero.R;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.google.android.material.button.MaterialButton;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * AtenderTurnoActivity — pantalla activa mientras el empleado atiende un turno.
 *
 * Responsabilidades:
 *  - Mostrar los datos del turno que se está atendiendo
 *  - Iniciar y mantener el cronómetro desde que se abre la activity
 *  - Botón "Finalizar" → llama PATCH /turnos/finalizar/:id y regresa al dashboard
 */
public class AtenderTurnoActivity extends AppCompatActivity {

    // Extras del Intent
    public static final String EXTRA_TURNO_ID     = "TURNO_ID";
    public static final String EXTRA_NUMERO_TURNO = "NUMERO_TURNO";
    public static final String EXTRA_TRAMITE      = "TRAMITE";
    public static final String EXTRA_CLIENTE      = "CLIENTE";
    public static final String EXTRA_CLIENTE_FOTO_URL = "CLIENTE_FOTO_URL";
    public static final String EXTRA_SUCURSAL     = "SUCURSAL";
    public static final String EXTRA_HORA_INICIO  = "HORA_INICIO";

    // Views
    private TextView       tvNumeroTurnoGrande;
    private TextView       tvTramiteAtender;
    private TextView       tvCronometro;
    private TextView       tvClienteAtender;
    private TextView       tvSucursalAtender;
    private TextView       tvHoraInicioAtender;
    private MaterialButton btnFinalizarTurno;
    private android.view.View layoutClienteFoto;
    private ImageView      ivClienteFoto;

    // Estado
    private int    turnoId;
    private long   inicioMs;   // System.currentTimeMillis() cuando empieza el cronómetro

    // Cronómetro
    private final Handler  cronometroHandler  = new Handler(Looper.getMainLooper());
    private final Runnable cronometroRunnable = new Runnable() {
        @Override
        public void run() {
            actualizarCronometro();
            cronometroHandler.postDelayed(this, 1000L);
        }
    };

    // API
    private ColaCeroApiService api;

    // Lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atender_turno);

        api = RetrofitClient.getInstance().getApiService();

        bindViews();
        obtenerDatosDelIntent();
        configurarListeners();

        // Ajustar el bottom padding según los insets de la barra de navegación del sistema
        View bottomButtonLayout = findViewById(R.id.layoutBottomButton);
        if (bottomButtonLayout != null) {
            int paddingLeft = bottomButtonLayout.getPaddingLeft();
            int paddingTop = bottomButtonLayout.getPaddingTop();
            int paddingRight = bottomButtonLayout.getPaddingRight();
            int paddingBottom = bottomButtonLayout.getPaddingBottom();
            ViewCompat.setOnApplyWindowInsetsListener(bottomButtonLayout, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom + systemBars.bottom);
                return insets;
            });
        }

        // Inicia el cronómetro
        inicioMs = System.currentTimeMillis();
        cronometroHandler.post(cronometroRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cronometroHandler.removeCallbacks(cronometroRunnable);
    }


    // Inicialización


    private void bindViews() {
        tvNumeroTurnoGrande  = findViewById(R.id.tvNumeroTurnoGrande);
        tvTramiteAtender     = findViewById(R.id.tvTramiteAtender);
        tvCronometro         = findViewById(R.id.tvCronometro);
        tvClienteAtender     = findViewById(R.id.tvClienteAtender);
        tvSucursalAtender    = findViewById(R.id.tvSucursalAtender);
        tvHoraInicioAtender  = findViewById(R.id.tvHoraInicioAtender);
        btnFinalizarTurno    = findViewById(R.id.btnFinalizarTurno);
        layoutClienteFoto    = findViewById(R.id.layoutClienteFoto);
        ivClienteFoto        = findViewById(R.id.ivClienteFoto);
    }

    private void obtenerDatosDelIntent() {
        Intent i = getIntent();
        turnoId = i.getIntExtra(EXTRA_TURNO_ID, -1);

        String numeroTurno = i.getStringExtra(EXTRA_NUMERO_TURNO);
        String tramite     = i.getStringExtra(EXTRA_TRAMITE);
        String cliente     = i.getStringExtra(EXTRA_CLIENTE);
        String clienteFotoUrl = i.getStringExtra(EXTRA_CLIENTE_FOTO_URL);
        String sucursal    = i.getStringExtra(EXTRA_SUCURSAL);
        String horaInicio  = i.getStringExtra(EXTRA_HORA_INICIO);

        tvNumeroTurnoGrande.setText(numeroTurno != null ? numeroTurno : "—");
        tvTramiteAtender.setText(tramite         != null ? tramite     : "—");
        tvClienteAtender.setText(cliente         != null ? cliente     : "—");
        tvSucursalAtender.setText(sucursal       != null ? sucursal    : "—");
        tvHoraInicioAtender.setText(formatearHora(horaInicio));

        if (clienteFotoUrl != null && !clienteFotoUrl.isEmpty()) {
            layoutClienteFoto.setVisibility(android.view.View.VISIBLE);
            Glide.with(this)
                    .load(clienteFotoUrl)
                    .transform(new CircleCrop())
                    .placeholder(R.drawable.bg_logo_circle)
                    .into(ivClienteFoto);
        } else {
            layoutClienteFoto.setVisibility(android.view.View.GONE);
        }
    }

    private void configurarListeners() {
        // Botón atrás
        findViewById(R.id.btnAtras).setOnClickListener(v ->
                confirmarSalida());

        // Botón finalizar
        btnFinalizarTurno.setOnClickListener(v ->
                confirmarFinalizar());
    }

    // Cronómetro

    private void actualizarCronometro() {
        long transcurrido = System.currentTimeMillis() - inicioMs;
        long segundos     = (transcurrido / 1000) % 60;
        long minutos      = (transcurrido / 60000) % 60;
        long horas        = transcurrido / 3600000;

        String texto;
        if (horas > 0) {
            texto = String.format(Locale.getDefault(), "%02d:%02d:%02d", horas, minutos, segundos);
        } else {
            texto = String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos);
        }
        tvCronometro.setText(texto);
    }

    // Acciones

    private void confirmarFinalizar() {
        new AlertDialog.Builder(this)
                .setTitle("Finalizar atención")
                .setMessage("¿Confirmas que terminaste de atender este turno?")
                .setPositiveButton("Finalizar", (d, w) -> finalizarTurno())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarSalida() {
        new AlertDialog.Builder(this)
                .setTitle("¿Salir?")
                .setMessage("El turno seguirá en estado 'atendiendo'. ¿Deseas regresar al dashboard sin finalizar?")
                .setPositiveButton("Sí, regresar", (d, w) -> finish())
                .setNegativeButton("Quedarme", null)
                .show();
    }

    private void finalizarTurno() {
        if (turnoId == -1) {
            Toast.makeText(this, "Error: ID de turno inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        btnFinalizarTurno.setEnabled(false);
        btnFinalizarTurno.setText("Finalizando…");

        api.finalizarTurno(turnoId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AtenderTurnoActivity.this,
                            "Turno finalizado con éxito", Toast.LENGTH_SHORT).show();
                    cronometroHandler.removeCallbacks(cronometroRunnable);
                    calcularYGuardarPromedio();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(AtenderTurnoActivity.this,
                            "Error al finalizar: " + response.code(), Toast.LENGTH_SHORT).show();
                    btnFinalizarTurno.setEnabled(true);
                    btnFinalizarTurno.setText("Finalizar atención");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(AtenderTurnoActivity.this,
                        "Sin conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                btnFinalizarTurno.setEnabled(true);
                btnFinalizarTurno.setText("Finalizar atención");
            }
        });
    }

    // Helpers

    /**
     * Convierte la ISO-8601 del backend a hora local legible "HH:mm"
     */
    private String formatearHora(String iso) {
        if (iso == null || iso.isEmpty()) return "—";
        String[] formatos = {
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd HH:mm:ss"
        };
        for (String fmt : formatos) {
            try {
                SimpleDateFormat sdfIn = new SimpleDateFormat(fmt, Locale.getDefault());
                sdfIn.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date fecha = sdfIn.parse(iso);
                if (fecha == null) continue;
                SimpleDateFormat sdfOut = new SimpleDateFormat("HH:mm", Locale.getDefault());
                return sdfOut.format(fecha);
            } catch (ParseException ignored) { /* intenta siguiente */ }
        }
        return iso; // fallback: devuelve el string tal cual
    }

    // Cálculo de Tiempo Promedio
    private void calcularYGuardarPromedio() {
        // 1. Calculamos cuánto duró este turno específico
        long finMs = System.currentTimeMillis();
        long duracionMilisegundos = finMs - inicioMs;

        // Convertimos a minutos. Si duró menos de 1 minuto, lo redondeamos a 1 para no tener promedios en 0
        long duracionMinutos = duracionMilisegundos / 60000;
        if (duracionMinutos == 0 && duracionMilisegundos > 0) {
            duracionMinutos = 1;
        }

        // 2. Abrimos las preferencias locales para guardar los datos
        android.content.SharedPreferences prefs = getSharedPreferences("TiemposColaCero", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();

        // 3. Recuperamos el historial
        long tiempoTotalAcumulado = prefs.getLong("tiempoTotal", 0);
        int turnosAtendidos = prefs.getInt("turnosAtendidos", 0);

        // 4. Sumamos la nueva atención
        tiempoTotalAcumulado += duracionMinutos;
        turnosAtendidos += 1;

        // 5. Calculamos el nuevo promedio (evitando división por cero por si acaso)
        long promedioActual = 5; // Tiempo por defecto
        if (turnosAtendidos > 0) {
            promedioActual = tiempoTotalAcumulado / turnosAtendidos;
        }

        // 6. Guardamos los valores actualizados
        editor.putLong("tiempoTotal", tiempoTotalAcumulado);
        editor.putInt("turnosAtendidos", turnosAtendidos);
        editor.putLong("promedioActual", promedioActual);
        editor.apply();
    }
}
