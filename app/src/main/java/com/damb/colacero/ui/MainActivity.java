package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * MainActivity — pantalla principal del cliente.
 *
 * Responsabilidades:
 *  - Observar SucursalViewModel para mostrar la lista dinámica de sucursales
 *  - Navegar a PedirTurnoActivity al hacer clic en una sucursal
 *  - Mostrar estados de carga y error
 */
public class MainActivity extends AppCompatActivity
        implements SucursalAdapter.OnSucursalClickListener {

    // Views
    private RecyclerView  rvSucursales;
    private ProgressBar   progressBar;
    private LinearLayout  layoutError;
    private TextView      tvError;
    private Button        btnReintentar;

    private ImageButton btnLogout;
    private TextView      tvSaludo;

    // Tarjeta del turno activo
    private MaterialCardView cardTurnoActivo;
    private TextView         tvNumeroTurnoActivo;
    private TextView         tvTiempoEsperaActivo;
    private TextView         tvDetalleTurnoActivo;

    // MVVM
    private SucursalViewModel viewModel;
    private SucursalAdapter   adapter;

    // Lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(SucursalViewModel.class);

        bindViews();
        configurarRecyclerView();
        observarViewModel();
        configurarListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDatosUsuario();
        cargarTurnoActivo();
    }

    // Inicialización

    private void bindViews() {
        rvSucursales  = findViewById(R.id.rvSucursales);   // añadir este ID en activity_main.xml
        progressBar   = findViewById(R.id.progressBar);    // añadir en activity_main.xml
        layoutError   = findViewById(R.id.layoutError);    // añadir en activity_main.xml
        tvError       = findViewById(R.id.tvError);        // añadir en activity_main.xml
        btnReintentar = findViewById(R.id.btnReintentar);  // añadir en activity_main.xml
        tvSaludo      = findViewById(R.id.tvSaludo);

        cardTurnoActivo      = findViewById(R.id.cardTurnoActivo);
        tvNumeroTurnoActivo  = findViewById(R.id.tvNumeroTurnoActivo);
        tvTiempoEsperaActivo = findViewById(R.id.tvTiempoEsperaActivo);
        tvDetalleTurnoActivo = findViewById(R.id.tvDetalleTurnoActivo);
        btnLogout            = findViewById(R.id.btnLogout);
    }

    private void configurarRecyclerView() {
        adapter = new SucursalAdapter(this);
        rvSucursales.setLayoutManager(new LinearLayoutManager(this));
        rvSucursales.setAdapter(adapter);
        rvSucursales.setNestedScrollingEnabled(false);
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

    private void cargarTurnoActivo() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        ColaCeroApiService api = RetrofitClient.getInstance().getApiService();
        api.getTurnoActivoUsuario(uid).enqueue(new Callback<TurnoResponse>() {
            @Override
            public void onResponse(Call<TurnoResponse> call, Response<TurnoResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TurnoResponse turno = response.body();
                    if (turno.getNumeroTurno() != null) {
                        // Hay un turno activo
                        tvNumeroTurnoActivo.setText(turno.getNumeroTurno());
                        
                        // "tb de 'No hay turnos activos' tambien de cambiar a por ejemplo 'hay turnos activos'"
                        String desc = "Hay turnos activos";
                        if (turno.getTramite() != null && turno.getSucursal() != null) {
                            desc += ": " + turno.getTramite() + " en " + turno.getSucursal();
                        }
                        tvDetalleTurnoActivo.setText(desc);
                        
                        // Configurar click listener para ir a TurnoDetalleActivity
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
                        mostrarSinTurnoActivo();
                    }
                } else {
                    mostrarSinTurnoActivo();
                }
            }

            @Override
            public void onFailure(Call<TurnoResponse> call, Throwable t) {
                mostrarSinTurnoActivo();
            }
        });
    }

    private void mostrarSinTurnoActivo() {
        tvNumeroTurnoActivo.setText("--");
        tvDetalleTurnoActivo.setText("No hay turnos activos");
        cardTurnoActivo.setOnClickListener(null);
    }


    // Observar ViewModel

    private void observarViewModel() {
        viewModel.sucursales.observe(this, resource -> {
            switch (resource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    layoutError.setVisibility(View.GONE);
                    rvSucursales.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    layoutError.setVisibility(View.GONE);
                    rvSucursales.setVisibility(View.VISIBLE);
                    adapter.setSucursales(resource.data);
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    rvSucursales.setVisibility(View.GONE);
                    tvError.setText(resource.message);
                    layoutError.setVisibility(View.VISIBLE);
                    break;
            }
        });
    }

    // Listeners

    private void configurarListeners() {
        btnReintentar.setOnClickListener(v -> viewModel.cargarSucursales());

        btnLogout.setOnClickListener(v -> {
            // Cierra sesion local y en Firebase, y regresa al Login
            new SessionManager(this).clear();
            AuthRepository.getInstance().cerrarSesion();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    // Callback del Adapter → navegar a PedirTurnoActivity

    @Override
    public void onSucursalClick(Sucursal sucursal) {
        Intent intent = new Intent(this, PedirTurnoActivity.class);

        // Datos que PedirTurnoActivity necesita en su obtenerDatosDeIntent()
        intent.putExtra("id_sucursal",     sucursal.getId());
        intent.putExtra("nombre_sucursal", sucursal.getNombre());
        intent.putExtra("institucion",     "ColaCero");      // TODO: vendrá del modelo cuando la API lo devuelva
        intent.putExtra("direccion",       sucursal.getUbicacion() != null ? sucursal.getUbicacion() : "");
        intent.putExtra("horario",         "Lun-Vie 8-17h"); // TODO: campo horario en API
        intent.putExtra("telefono",        "");               // TODO: campo telefono en API
        intent.putExtra("rating",          "");               // TODO: campo rating en API
        intent.putExtra("estado",          "Abierta");        // TODO: lógica real de horario
        intent.putExtra("tiempo_espera",   "");               // TODO: motor de estimación

        startActivity(intent);
    }
}
