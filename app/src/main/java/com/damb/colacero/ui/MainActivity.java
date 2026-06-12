package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.Sucursal;
import com.damb.colacero.network.dto.TurnoResponse;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.repository.AuthRepository;
import com.damb.colacero.util.SessionManager;
import com.damb.colacero.viewmodel.SucursalViewModel;
import com.google.android.material.card.MaterialCardView;
import com.damb.colacero.util.TurnoCacheManager;
import com.damb.colacero.network.dto.TurnoHistorial;
import com.damb.colacero.util.HistorialManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.damb.colacero.network.dto.UsuarioRequest;
import com.damb.colacero.network.dto.UsuarioResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;

/**
 * MainActivity — pantalla principal del cliente.
 *
 * Responsabilidades:
 *  - Observar SucursalViewModel para mostrar la lista dinámica de sucursales
 *  - Navegar a PedirTurnoActivity al hacer clic en una sucursal
 *  - Mostrar estados de carga y error
 */
public class MainActivity extends AppCompatActivity {

    // Views
    private ImageButton btnLogout;
    private TextView      tvSaludo;
    private EditText etBuscarSucursal;

    // Trámites Recientes
    private RecyclerView rvUltimosTramites;
    private TextView tvSinUltimosTramites;
    private HistorialManager historialManager;
    
    // Bottom Nav
    private LinearLayout btnNavMapa;
    private LinearLayout btnNavHistorial;
    private LinearLayout btnNavPerfil;

    // Tarjeta del turno activo y Offline
    private MaterialCardView cardTurnoActivo;
    private TextView         tvNumeroTurnoActivo;
    private TextView         tvTiempoEsperaActivo;
    private TextView         tvDetalleTurnoActivo;
    private View             layoutOffline;
    private View             layoutContenidoOnline;
    private Button           btnReintentarOffline;

    // Red y Caché
    private TurnoCacheManager  cacheManager;
    private ColaCeroApiService api;

    // Polling refresco
    private final android.os.Handler handlerRefresco = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable runnableRefresco = new Runnable() {
        @Override
        public void run() {
            sincronizarTurnoActivo();
            handlerRefresco.postDelayed(this, 15000);
        }
    };

    // Lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cacheManager = new TurnoCacheManager(this);
        api = RetrofitClient.getInstance().getApiService();
        historialManager = new HistorialManager(this);

        bindViews();
        configurarRecyclerView();
        configurarListeners();
        
        // Sincronizar usuario con backend por si la BD fue limpiada o se desincronizó
        sincronizarUsuarioBackend();
    }

    private void sincronizarUsuarioBackend() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String nombre = (user.getDisplayName() != null) ? user.getDisplayName() : "Usuario";
            String email = (user.getEmail() != null) ? user.getEmail() : "";
            UsuarioRequest req = new UsuarioRequest(user.getUid(), email, nombre);
            api.registrarOActualizarUsuario(req).enqueue(new Callback<UsuarioResponse>() {
                @Override
                public void onResponse(Call<UsuarioResponse> call, Response<UsuarioResponse> response) {
                    // Silencioso, si falla no interrumpimos la app
                }
                @Override
                public void onFailure(Call<UsuarioResponse> call, Throwable t) {
                    // Silencioso
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && !user.isEmailVerified()) {
            Intent intent = new Intent(this, EmailVerificationActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
        cargarTurnoDesdeCache();
        sincronizarTurnoActivo();
        cargarDatosUsuario();
        sincronizarHistorialServidor();
        cargarUltimosTramites();

        // Iniciar polling de actualización
        handlerRefresco.removeCallbacks(runnableRefresco);
        handlerRefresco.postDelayed(runnableRefresco, 15000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handlerRefresco.removeCallbacks(runnableRefresco);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handlerRefresco.removeCallbacks(runnableRefresco);
    }

    // Inicialización

    private void bindViews() {
        tvSaludo      = findViewById(R.id.tvSaludo);
        etBuscarSucursal = findViewById(R.id.etBuscarSucursal);

        rvUltimosTramites = findViewById(R.id.rvUltimosTramites);
        tvSinUltimosTramites = findViewById(R.id.tvSinUltimosTramites);
        btnNavMapa = findViewById(R.id.btnNavMapa);
        btnNavHistorial = findViewById(R.id.btnNavHistorial);
        btnNavPerfil = findViewById(R.id.btnNavPerfil);

        cardTurnoActivo       = findViewById(R.id.cardTurnoActivo);
        tvNumeroTurnoActivo   = findViewById(R.id.tvNumeroTurnoActivo);
        tvTiempoEsperaActivo  = findViewById(R.id.tvTiempoEsperaActivo);
        tvDetalleTurnoActivo  = findViewById(R.id.tvDetalleTurnoActivo);
        btnLogout             = findViewById(R.id.btnLogout);
        layoutOffline         = findViewById(R.id.layoutOffline);
        layoutContenidoOnline = findViewById(R.id.layoutContenidoOnline);
        btnReintentarOffline  = findViewById(R.id.btnReintentarOffline);
    }

    private void configurarRecyclerView() {
        rvUltimosTramites.setLayoutManager(new LinearLayoutManager(this));
        rvUltimosTramites.setNestedScrollingEnabled(false);
    }

    private void cargarDatosUsuario() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String nombre = user.getDisplayName();
            if (nombre != null && !nombre.isEmpty()) {
                tvSaludo.setText("¡Hola, " + nombre + "!");
            } else {
                tvSaludo.setText("¡Bienvenido!");
            }
        }
    }

    // cargarTurnoActivo removed in favor of sincronizarTurnoActivo


    // Observar ViewModel

    // Observar ViewModel - Removido

    // ═══════════════════════════════════════════════════════════════════════════
    // Turno Activo (Offline y Red)
    // ═══════════════════════════════════════════════════════════════════════════

    private void cargarTurnoDesdeCache() {
        if (cacheManager.hayTurnoActivo()) {
            cardTurnoActivo.setVisibility(View.VISIBLE);
            tvNumeroTurnoActivo.setText(cacheManager.getNumeroTurno());
            
            String detalle = cacheManager.getTramiteNombre() + " • " + cacheManager.getEstado();
            tvDetalleTurnoActivo.setText(detalle);

            android.content.SharedPreferences prefs = getSharedPreferences("TiemposColaCero", MODE_PRIVATE);
            long promedioEspera = prefs.getLong("promedioActual", 5);
            tvTiempoEsperaActivo.setText("~" + promedioEspera + " min");
            
            cardTurnoActivo.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, TurnoDetalleActivity.class);
                intent.putExtra("NUMERO_TURNO", cacheManager.getNumeroTurno());
                intent.putExtra("TRAMITE", cacheManager.getTramiteNombre());
                intent.putExtra("ESTADO", cacheManager.getEstado());
                startActivity(intent);
            });
        } else {
            cardTurnoActivo.setVisibility(View.GONE);
            cardTurnoActivo.setOnClickListener(null);
        }
    }

    private void sincronizarTurnoActivo() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        api.getTurnoActivoUsuario(user.getUid()).enqueue(new Callback<TurnoResponse>() {
            @Override
            public void onResponse(Call<TurnoResponse> call, Response<TurnoResponse> response) {
                if (layoutOffline.getVisibility() == View.VISIBLE) {
                    layoutOffline.setVisibility(View.GONE);
                    layoutContenidoOnline.setVisibility(View.VISIBLE);
                }

                if (response.isSuccessful() && response.body() != null) {
                    TurnoResponse turno = response.body();
                    
                    if (turno.getId() != 0 && turno.getNumeroTurno() != null) {
                        cacheManager.guardarTurnoActivo(turno, null);
                        cargarTurnoDesdeCache();
                        
                        cardTurnoActivo.setOnClickListener(v -> {
                            Intent intent = new Intent(MainActivity.this, TurnoDetalleActivity.class);
                            intent.putExtra("TURNO_ID", turno.getId());
                            intent.putExtra("NUMERO_TURNO", turno.getNumeroTurno());
                            intent.putExtra("TRAMITE", turno.getTramite());
                            intent.putExtra("SUCURSAL", turno.getSucursal());
                            intent.putExtra("ESTADO", turno.getEstado());
                            startActivity(intent);
                        });
                    } else {
                        cacheManager.limpiarTurnoActivo();
                        cargarTurnoDesdeCache();
                    }
                } else if (response.code() == 404) {
                    cacheManager.limpiarTurnoActivo();
                    cargarTurnoDesdeCache();
                }
            }

            @Override
            public void onFailure(Call<TurnoResponse> call, Throwable t) {
                layoutOffline.setVisibility(View.VISIBLE);
                layoutContenidoOnline.setVisibility(View.GONE);
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Listeners

    private void configurarListeners() {
        btnNavMapa.setOnClickListener(v -> {
            startActivity(new Intent(this, MapaActivity.class));
        });
        
        btnNavHistorial.setOnClickListener(v -> {
            startActivity(new Intent(this, HistorialActivity.class));
        });

        btnNavPerfil.setOnClickListener(v -> {
            startActivity(new Intent(this, PerfilActivity.class));
        });

        findViewById(R.id.tvVerTodoHistorial).setOnClickListener(v -> {
            startActivity(new Intent(this, HistorialActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            // Cierra sesion local y en Firebase, y regresa al Login
            new SessionManager(this).clear();
            AuthRepository.getInstance().cerrarSesion();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnReintentarOffline.setOnClickListener(v -> {
            sincronizarTurnoActivo();
        });

        // Configurar buscador
        etBuscarSucursal.setOnClickListener(v -> {
            String query = etBuscarSucursal.getText().toString().trim();
            Intent intent = new Intent(MainActivity.this, BuscarSucursalActivity.class);
            intent.putExtra("SEARCH_QUERY", query);
            startActivity(intent);
        });

        etBuscarSucursal.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH ||
                actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE ||
                (event != null && event.getAction() == android.view.KeyEvent.ACTION_DOWN &&
                 event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER)) {
                
                String query = etBuscarSucursal.getText().toString().trim();
                Intent intent = new Intent(MainActivity.this, BuscarSucursalActivity.class);
                intent.putExtra("SEARCH_QUERY", query);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    private void cargarUltimosTramites() {
        List<TurnoHistorial> recientes = historialManager.obtenerUltimosTresAccesosRapidos();
        if (recientes.isEmpty()) {
            rvUltimosTramites.setVisibility(View.GONE);
            tvSinUltimosTramites.setVisibility(View.VISIBLE);
        } else {
            rvUltimosTramites.setVisibility(View.VISIBLE);
            tvSinUltimosTramites.setVisibility(View.GONE);
            
            UltimosTramitesAdapter ultimosAdapter = new UltimosTramitesAdapter(recientes, turno -> {
                Intent intent = new Intent(this, PedirTurnoActivity.class);
                intent.putExtra("id_sucursal", turno.getIdSucursal());
                intent.putExtra("nombre_sucursal", turno.getNombreSucursal());
                intent.putExtra("estado", "Abierta");
                startActivity(intent);
            });
            rvUltimosTramites.setAdapter(ultimosAdapter);
        }
    }

    private void sincronizarHistorialServidor() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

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
                    cargarUltimosTramites();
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
