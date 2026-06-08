package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.damb.colacero.R;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.AtenderSiguienteRequest;
import com.damb.colacero.network.dto.CancelarTurnoRequest;
import com.damb.colacero.network.dto.TurnoResponse;
import com.damb.colacero.util.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * EmpleadoDashboardActivity — pantalla principal del empleado.
 *
 * Responsabilidades:
 *  - Cargar y mostrar la cola de turnos de la sucursal asignada
 *  - Auto-refresh cada 30 segundos
 *  - Al hacer clic en un turno: mostrar BottomSheet con CANCELAR / ATENDER
 *  - ATENDER → llama PATCH /turnos/atender-siguiente y navega a AtenderTurnoActivity
 *  - CANCELAR turno → llama PATCH /turnos/cancelar/:id
 */
public class EmpleadoDashboardActivity extends AppCompatActivity
        implements TurnoAdapter.OnTurnoClickListener {

    //  Constante de auto-refresh
    private static final long REFRESH_INTERVAL_MS = 30_000L;

    //Views
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView       rvTurnos;
    private ProgressBar        progressBar;
    private LinearLayout       layoutVacio;
    private LinearLayout       layoutError;
    private TextView           tvError;
    private Button             btnReintentar;
    private TextView           tvSaludoEmpleado;
    private TextView           tvSucursalEmpleado;
    private TextView           tvContadorTurnos;
    private TextView           tvInfoCaja;
    private TextView           tvAvatar;

    //  MVVM / datos
    private TurnoAdapter     adapter;
    private SessionManager   sessionManager;
    private ColaCeroApiService api;
    private int              idSucursal = -1;
    private String           firebaseUid;

    // Auto-refresh handler
    private final Handler  autoRefreshHandler  = new Handler(Looper.getMainLooper());
    private final Runnable autoRefreshRunnable = () -> {
        cargarTurnos();
        programarAutoRefresh(); // reprograma
    };

    // Lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empleado_dashboard);

        api            = RetrofitClient.getInstance().getApiService();
        sessionManager = new SessionManager(this);

        // Obtener UID y sucursal de la sesión
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            irALogin();
            return;
        }
        firebaseUid = user.getUid();
        idSucursal  = sessionManager.getSucursalId();

        bindViews();
        configurarRecyclerView();
        configurarListeners();
        mostrarInfoEmpleado(user);
        cargarTurnos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresca la lista cuando volvemos de AtenderTurnoActivity
        cargarTurnos();
        programarAutoRefresh();
    }

    @Override
    protected void onPause() {
        super.onPause();
        cancelarAutoRefresh();
    }

    // Inicialización

    private void bindViews() {
        swipeRefresh       = findViewById(R.id.swipeRefresh);
        rvTurnos           = findViewById(R.id.rvTurnos);
        progressBar        = findViewById(R.id.progressBar);
        layoutVacio        = findViewById(R.id.layoutVacio);
        layoutError        = findViewById(R.id.layoutError);
        tvError            = findViewById(R.id.tvError);
        btnReintentar      = findViewById(R.id.btnReintentar);
        tvSaludoEmpleado   = findViewById(R.id.tvSaludoEmpleado);
        tvSucursalEmpleado = findViewById(R.id.tvSucursalEmpleado);
        tvContadorTurnos   = findViewById(R.id.tvContadorTurnos);
        tvInfoCaja         = findViewById(R.id.tvInfoCaja);
        tvAvatar           = findViewById(R.id.tvAvatar);
    }

    private void configurarRecyclerView() {
        adapter = new TurnoAdapter(this);
        rvTurnos.setLayoutManager(new LinearLayoutManager(this));
        rvTurnos.setAdapter(adapter);
    }

    private void configurarListeners() {
        swipeRefresh.setOnRefreshListener(this::cargarTurnos);
        btnReintentar.setOnClickListener(v -> cargarTurnos());
        findViewById(R.id.btnLogout).setOnClickListener(v -> cerrarSesion());
    }

    private void mostrarInfoEmpleado(FirebaseUser user) {
        String nombre = user.getDisplayName();
        if (nombre != null && !nombre.isEmpty()) {
            tvSaludoEmpleado.setText("¡Hola, " + nombre + "!");
            tvAvatar.setText(nombre.substring(0, 1).toUpperCase());
        } else {
            tvSaludoEmpleado.setText("¡Hola, Empleado!");
            tvAvatar.setText("E");
        }

        // Fondo circular del contenedor del avatar
        View avatarContainer = (View) tvAvatar.getParent();
        if (avatarContainer != null) {
            android.graphics.drawable.GradientDrawable avatarBg = new android.graphics.drawable.GradientDrawable();
            avatarBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            avatarBg.setColor(0x33FFFFFF); // blanco semi-transparente
            avatarContainer.setBackground(avatarBg);
        }

        // Sucursal
        if (idSucursal != -1) {
            tvSucursalEmpleado.setText("Sucursal #" + idSucursal);
        }
    }

    // Carga de datos

    private void cargarTurnos() {
        if (idSucursal == -1) {
            mostrarError("No tienes una sucursal asignada.");
            swipeRefresh.setRefreshing(false);
            return;
        }

        mostrarCargando(true);

        api.getTurnosPorSucursal(idSucursal).enqueue(new Callback<List<TurnoResponse>>() {
            @Override
            public void onResponse(Call<List<TurnoResponse>> call, Response<List<TurnoResponse>> response) {
                swipeRefresh.setRefreshing(false);
                mostrarCargando(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<TurnoResponse> turnos = response.body();
                    adapter.setTurnos(turnos);

                    int n = turnos.size();
                    tvContadorTurnos.setText(n + " en espera");

                    if (n == 0) {
                        mostrarVacio(true);
                    } else {
                        mostrarVacio(false);
                    }
                } else {
                    mostrarError("Error " + response.code() + " al obtener turnos.");
                }
            }

            @Override
            public void onFailure(Call<List<TurnoResponse>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                mostrarCargando(false);
                mostrarError("Sin conexión: " + t.getMessage());
            }
        });
    }

    // Callback click de turno → BottomSheet

    @Override
    public void onTurnoClick(TurnoResponse turno) {
        mostrarBottomSheetTurno(turno);
    }

    private void mostrarBottomSheetTurno(TurnoResponse turno) {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_turno, null);
        sheet.setContentView(sheetView);

        // Datos en el sheet
        TextView tvSheetNumero  = sheetView.findViewById(R.id.tvSheetNumero);
        TextView tvSheetTramite = sheetView.findViewById(R.id.tvSheetTramite);
        TextView tvSheetCliente = sheetView.findViewById(R.id.tvSheetCliente);
        MaterialButton btnAtender  = sheetView.findViewById(R.id.btnSheetAtender);
        MaterialButton btnCancelar = sheetView.findViewById(R.id.btnSheetCancelarTurno);
        TextView tvCerrar          = sheetView.findViewById(R.id.tvSheetCerrar);

        tvSheetNumero.setText(turno.getNumeroTurno() != null ? turno.getNumeroTurno() : "—");
        tvSheetTramite.setText(turno.getTramite()   != null ? turno.getTramite()   : "—");
        tvSheetCliente.setText(turno.getCliente()   != null ? turno.getCliente()   : "—");

        // ATENDER
        btnAtender.setOnClickListener(v -> {
            sheet.dismiss();
            atenderSiguienteTurno();
        });

        // CANCELAR TURNO (eliminar de la cola)
        btnCancelar.setOnClickListener(v -> {
            sheet.dismiss();
            cancelarTurno(turno);
        });

        // Cerrar sin hacer nada
        tvCerrar.setOnClickListener(v -> sheet.dismiss());

        sheet.show();
    }

    // Acciones

    /** Llama PATCH /turnos/atender-siguiente y abre AtenderTurnoActivity */
    private void atenderSiguienteTurno() {
        if (idSucursal == -1) return;

        mostrarCargando(true);
        AtenderSiguienteRequest req = new AtenderSiguienteRequest(idSucursal, firebaseUid);

        api.atenderSiguiente(req).enqueue(new Callback<TurnoResponse>() {
            @Override
            public void onResponse(Call<TurnoResponse> call, Response<TurnoResponse> response) {
                mostrarCargando(false);
                if (response.isSuccessful() && response.body() != null) {
                    TurnoResponse turnoAsignado = response.body();
                    abrirAtenderTurno(turnoAsignado);
                } else if (response.code() == 404) {
                    Toast.makeText(EmpleadoDashboardActivity.this,
                            "No hay turnos en espera", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(EmpleadoDashboardActivity.this,
                            "Error al atender turno: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TurnoResponse> call, Throwable t) {
                mostrarCargando(false);
                Toast.makeText(EmpleadoDashboardActivity.this,
                        "Sin conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Llama PATCH /turnos/cancelar/:id */
    private void cancelarTurno(TurnoResponse turno) {
        CancelarTurnoRequest req = new CancelarTurnoRequest(firebaseUid);

        api.cancelarTurno(turno.getId(), req).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EmpleadoDashboardActivity.this,
                            "Turno " + turno.getNumeroTurno() + " cancelado", Toast.LENGTH_SHORT).show();
                    cargarTurnos(); // refresca lista
                } else {
                    Toast.makeText(EmpleadoDashboardActivity.this,
                            "Error al cancelar turno: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(EmpleadoDashboardActivity.this,
                        "Sin conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abrirAtenderTurno(TurnoResponse turno) {
        Intent intent = new Intent(this, AtenderTurnoActivity.class);
        intent.putExtra("TURNO_ID",     turno.getId());
        intent.putExtra("NUMERO_TURNO", turno.getNumeroTurno());
        intent.putExtra("TRAMITE",      turno.getTramite());
        intent.putExtra("CLIENTE",      turno.getCliente());
        intent.putExtra("CLIENTE_FOTO_URL", turno.getClienteFotoUrl());
        intent.putExtra("SUCURSAL",     turno.getSucursal());
        intent.putExtra("HORA_INICIO",  turno.getHoraInicio());
        startActivity(intent);
    }

    // Auto-refresh

    private void programarAutoRefresh() {
        cancelarAutoRefresh();
        autoRefreshHandler.postDelayed(autoRefreshRunnable, REFRESH_INTERVAL_MS);
    }

    private void cancelarAutoRefresh() {
        autoRefreshHandler.removeCallbacks(autoRefreshRunnable);
    }

    // Navegación

    private void cerrarSesion() {
        cancelarAutoRefresh();
        FirebaseAuth.getInstance().signOut();
        sessionManager.clear();
        irALogin();
    }

    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Helpers UI

    private void mostrarCargando(boolean cargando) {
        progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        if (cargando) {
            rvTurnos.setVisibility(View.GONE);
            layoutVacio.setVisibility(View.GONE);
            layoutError.setVisibility(View.GONE);
        }
    }

    private void mostrarVacio(boolean vacio) {
        layoutVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        rvTurnos.setVisibility(vacio ? View.GONE : View.VISIBLE);
        layoutError.setVisibility(View.GONE);
    }

    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        layoutError.setVisibility(View.VISIBLE);
        rvTurnos.setVisibility(View.GONE);
        layoutVacio.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);
    }
}
