package com.damb.colacero.ui;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessaging;
import com.damb.colacero.R;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.PedirTurnoRequest;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.Tramite;
import com.damb.colacero.network.TurnoResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedirTurnoActivity extends AppCompatActivity {
    private static final int NOTIF_PERMISSION_CODE = 100;

    // VIEWS DE LA ACTIVITY ------------------------------------
    private TextView tvSucursalNombre;
    private Spinner spinnerTramites;
    private ProgressBar progressCargaTramites;
    private TextView tvErrorTramites;
    private Button btnSolicitarTurno;
    private ProgressBar progressSolicitud;
    private LinearLayout cardTurnoResultado;
    private TextView tvNumeroTurno;
    private TextView tvEstado;
    private TextView tvTramiteSeleccionado;
    private TextView tvErrorSolicitud;

    //ESTADO -----------------------------------------------
    private ColaCeroApiService api;
    private List<Tramite> tramitesList = new ArrayList<>();
    private Tramite tramiteSeleccionado = null;
    private int idSucursal = -1;
    private String nombreSucursal = "";
    private String uid = "";

    //Lifecycle ----------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedir_turno);

        api = RetrofitClient.getInstance().getApiService();

        bindViews();
        obtenerDatosDeIntent();
        pedirPermisoNotificaciones();
        suscribirFCM();
        cargarTramites();
        configurarBoton();
    }

    // INICIALIZACION ---------------------------------------------
    private void bindViews() {
        tvSucursalNombre = findViewById(R.id.tvSucursalNombre);
        spinnerTramites = findViewById(R.id.spinnerTramites);
        progressCargaTramites = findViewById(R.id.progressCargaTramites);
        tvErrorTramites = findViewById(R.id.tvErrorTramites);
        btnSolicitarTurno = findViewById(R.id.btnSolicitarTurno);
        progressSolicitud = findViewById(R.id.progressSolicitud);
        cardTurnoResultado = findViewById(R.id.cardTurnoResultado);
        tvNumeroTurno = findViewById(R.id.tvNumeroTurno);
        tvEstado = findViewById(R.id.tvEstado);
        tvTramiteSeleccionado = findViewById(R.id.tvTramiteSeleccionado);
        tvErrorSolicitud = findViewById(R.id.tvErrorSolicitud);
    }

    private void obtenerDatosDeIntent() {
        //La activity anterior debe pasar datos extras, de ley
        //intent.putExtra("idSucursal", 1);
        //intent.putExtra("nombreSucursal", "Sucursal centro");
        idSucursal = getIntent().getIntExtra("idSucursal", -1);
        nombreSucursal = getIntent().getStringExtra("nombreSucursal") != null
                ? getIntent().getStringExtra("nombre_sucursal") : "Sucursal";

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        uid = (user != null) ? user.getUid() : "";

        tvSucursalNombre.setText("Sucursal: " + nombreSucursal);

        if (idSucursal == -1 || uid.isEmpty()) {
            mostrarError("Sesion invalida. Vuelve a iniciar sesion");
        }
    }

    private void pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        NOTIF_PERMISSION_CODE);
            }
        }
    }

    private void suscribirFCM() {
        if (uid.isEmpty()) return;
        FirebaseMessaging.getInstance().subscribeToTopic(uid)
                .addOnSuccessListener(unused -> { /* ok */})
                .addOnFailureListener(e -> { /* error */});
    }

    private void cargarTramites() {
        if (idSucursal == -1) return;
        mostrarEstadoCarga(true);
        tvErrorTramites.setVisibility(View.GONE);
        api.getTramitesPorSucursal(idSucursal).enqueue(new Callback<List<Tramite>>() {
            @Override
            public void onResponse(Call<List<Tramite>> call, Response<List<Tramite>> response) {
                mostrarEstadoCarga(false);

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    tramitesList = response.body();
                    poblarSpinner(tramitesList);
                    btnSolicitarTurno.setEnabled(true);
                } else {
                    tvErrorTramites.setText("No hay tramites disponibles");
                    tvErrorTramites.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<Tramite>> call, Throwable t) {
                mostrarEstadoCarga(false);
                tvErrorTramites.setText("Error al cargar los tramites");
                tvErrorTramites.setVisibility(View.VISIBLE);
            }
        });

    }

    private void poblarSpinner(List<Tramite> tramites) {
        ArrayAdapter<Tramite> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, tramites);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTramites.setAdapter(adapter);

        spinnerTramites.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tramiteSeleccionado = tramites.get(position);
                //tvTramiteSeleccionado.setText(tramiteSeleccionado.getNombre());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                tramiteSeleccionado = null;
            }
        });
    }

    //SOLICITAR TURNO ---------------------------------

    private void configurarBoton() {
        btnSolicitarTurno.setOnClickListener( v -> {
            if (tramiteSeleccionado == null) {
                Toast.makeText(this, "Selecciona un tramite", Toast.LENGTH_SHORT).show();
                return;
            }
            solicitarTurno(tramiteSeleccionado);
        });
    }
    private void solicitarTurno(Tramite tramite) {
        tvErrorSolicitud.setVisibility(View.GONE);
        cardTurnoResultado.setVisibility(View.GONE);

        btnSolicitarTurno.setEnabled(false);
        progressSolicitud.setVisibility(View.VISIBLE);

        PedirTurnoRequest request = new PedirTurnoRequest(uid, idSucursal, tramite.getId());

        api.postTurno(request).enqueue(new Callback<TurnoResponse>() {
            @Override
            public void onResponse(Call<TurnoResponse> call, Response<TurnoResponse> response) {
                progressSolicitud.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    TurnoResponse turno = response.body();
                    mostrarResultado(turno.getNumero_turno(), turno.getEstado(), tramite.getNombre());
                } else {
                    tvErrorSolicitud.setText("Error al registrar el turno (codigo " + response.code() + ")");
                    tvErrorSolicitud.setVisibility(View.VISIBLE);
                    btnSolicitarTurno.setEnabled(true);
                }
            }

            @Override
            public void onFailure(Call<TurnoResponse> call, Throwable t) {
                progressSolicitud.setVisibility(View.GONE);
                tvErrorSolicitud.setText("Error al registrar el turno");
                tvErrorSolicitud.setVisibility(View.VISIBLE);
                btnSolicitarTurno.setEnabled(true);
            }
        });
    }

//HELPERS DE UI

    private void mostrarResultado(String numeroTurno, String estado, String nombreTramite){
        tvNumeroTurno.setText(numeroTurno);
        tvTramiteSeleccionado.setText(nombreTramite);

        //Capitalizar primera letra del estado
        String estadoCap = estado.isEmpty() ? estado
                : estado.substring(0, 1).toUpperCase() + estado.substring(1);
        tvEstado.setText(estadoCap);

        cardTurnoResultado.setVisibility(View.VISIBLE);

        //El turno ya fue creadp - ocultar controles
        btnSolicitarTurno.setVisibility(View.GONE);
        btnSolicitarTurno.setEnabled(false);
    }

    private void mostrarEstadoCarga(boolean cargando) {
        progressCargaTramites.setVisibility(cargando ? View.VISIBLE : View.GONE);
        spinnerTramites.setEnabled(!cargando);
    }

    private void mostrarError(String mensaje) {
        tvErrorSolicitud.setText(mensaje);
        tvErrorSolicitud.setVisibility(View.VISIBLE);
        btnSolicitarTurno.setEnabled(false);
    }
}
