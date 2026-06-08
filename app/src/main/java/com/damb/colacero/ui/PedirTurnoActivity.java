package com.damb.colacero.ui;

import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessaging;
import com.damb.colacero.R;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.PedirTurnoRequest;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.dto.Tramite;
import com.damb.colacero.network.dto.TurnoResponse;
import com.damb.colacero.network.dto.Sucursal;
import com.damb.colacero.util.TurnoCacheManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;
import java.util.Locale;
import com.damb.colacero.util.HistorialManager;
import com.damb.colacero.network.dto.TurnoHistorial;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedirTurnoActivity extends AppCompatActivity implements TramiteAdapter.OnPedirTurnoListener {
    private static final int NOTIF_PERMISSION_CODE = 100;

    // VIEWS DE LA ACTIVITY HEADER ------------------------------------
    private TextView tvInstitucion;
    private TextView tvNombreSucursal;
    private TextView tvTiempoEspera;
    private TextView tvDireccion;
    private TextView tvEstadoSucursal;
    private TextView tvHorario;
    private TextView tvTelefono;
    private TextView tvLogoInicial;
    private ImageView ivLogoSucursal;   // logo desde Cloudinary

    // VIEWS DE LA ACTIVITY LISTA

    private TextView tvCantidadTramites;
    private ProgressBar progressCargaTramites;
    private LinearLayout layoutError;
    private TextView tvErrorTramites;
    private Button btnReintentar;
    private RecyclerView rvTramites;

    //ESTADO -----------------------------------------------
    private ColaCeroApiService api;
    private TramiteAdapter adapter;
    private List<Tramite> tramitesList = new ArrayList<>();

    private int idSucursal = -1;
    private String nombreSucursal = "";
    private String uid = "";
    private String logoUrl = null;
    private boolean turnoRegistradoConExito = false;

    //OVERLAY CONFIRMACION

    private View overlayTurno;
    private TextView tvNumeroTurno;
    private TextView tvTramiteConfirmado;
    private TextView tvEstadoTurno;
    private Button btnCerrarOverlay;

    //OVERLAY LOADING
    private View overlayLoading;

    // RASTREAR POSICION DEL BOTON PRESIONADO
    private int posicionEnProceso = -1;

    //Lifecycle ----------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedir_turno);

        api = RetrofitClient.getInstance().getApiService();

        bindViews();
        obtenerDatosDeIntent();
        cargarDatosSucursal();
        pedirPermisoNotificaciones();
        suscribirFCM();
        configurarRecyclerView();
        cargarTramites();
    }

    // INICIALIZACION ---------------------------------------------
    private void bindViews() {
        // Header
        tvInstitucion = findViewById(R.id.tvInstitucion);
        tvNombreSucursal = findViewById(R.id.tvNombreSucursal);
        tvTiempoEspera = findViewById(R.id.tvTiempoEspera);
        tvDireccion = findViewById(R.id.tvDireccion);
        tvEstadoSucursal = findViewById(R.id.tvEstadoSucursal);
        tvHorario = findViewById(R.id.tvHorario);
        tvTelefono = findViewById(R.id.tvTelefono);
        tvLogoInicial = findViewById(R.id.tvLogoInicial);
        ivLogoSucursal = findViewById(R.id.ivLogoSucursal);

        // Lista
        tvCantidadTramites = findViewById(R.id.tvCantidadTramites);
        progressCargaTramites = findViewById(R.id.progressCargaTramites);
        layoutError = findViewById(R.id.layoutError);
        tvErrorTramites = findViewById(R.id.tvErrorTramites);
        btnReintentar = findViewById(R.id.btnReintentar);
        rvTramites = findViewById(R.id.rvTramites);

        // Overlay
        overlayTurno = findViewById(R.id.overlayTurno);
        tvNumeroTurno = findViewById(R.id.tvNumeroTurno);
        tvTramiteConfirmado = findViewById(R.id.tvTramiteConfirmado);
        tvEstadoTurno = findViewById(R.id.tvEstadoTurno);
        btnCerrarOverlay = findViewById(R.id.btnCerrarOverlay);
        overlayLoading = findViewById(R.id.overlayLoading);

        // Botón atrás
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Reintentar
        btnReintentar.setOnClickListener(v -> cargarTramites());

        // Cerrar overlay de confirmación
        btnCerrarOverlay.setOnClickListener(v -> {
            overlayTurno.setVisibility(View.GONE);
            regresarAMainYLimpiarPila();
        });
    }

    private void obtenerDatosDeIntent() {
        /*  La Activity anterior debe pasar estos extras:
         *
         *  intent.putExtra("id_sucursal",     1);
         *  intent.putExtra("nombre_sucursal", "Suc. Santa Elena");
         *  intent.putExtra("institucion",     "Banco Agricola");
         *  intent.putExtra("direccion",       "Calle La Mascota #15");
         *  intent.putExtra("horario",         "Lun-Vie 8-17h");
         *  intent.putExtra("telefono",        "2246-0000");
         *  intent.putExtra("rating",          "4.2 / 5 (241)");
         *  intent.putExtra("estado",          "Abierta");        // "Abierta" | "Cerrada"
         *  intent.putExtra("tiempo_espera",   "~8 min espera");
         */
        idSucursal = getIntent().getIntExtra("id_sucursal", -1);
        nombreSucursal = getIntent().getStringExtra("nombre_sucursal") != null
                ? getIntent().getStringExtra("nombre_sucursal") : "Sucursal";

        String institucion = getIntent().getStringExtra("institucion");
        String direccion = getIntent().getStringExtra("direccion");
        String horario = getIntent().getStringExtra("horario");
        String telefono = getIntent().getStringExtra("telefono");
        String rating = getIntent().getStringExtra("rating");
        String estado = getIntent().getStringExtra("estado");
        String tiempoEspera = getIntent().getStringExtra("tiempo_espera");

        //LLENAR HEADER
        if (institucion != null) tvInstitucion.setText(institucion);
        tvNombreSucursal.setText(nombreSucursal);
        if (tiempoEspera != null) tvTiempoEspera.setText(tiempoEspera);
        if (direccion != null) tvDireccion.setText(direccion);
        if (estado != null) tvEstadoSucursal.setText(estado);
        if (horario != null) tvHorario.setText(horario);
        if (telefono != null) tvTelefono.setText(telefono);

        //Badge estado
        if ("Cerrado".equalsIgnoreCase(estado)) {
            tvEstadoSucursal.setText("Cerrado");
            tvEstadoSucursal.setBackgroundResource(R.drawable.bg_badge_cerrada);
        } else {
            tvEstadoSucursal.setText("Abierto");
            tvEstadoSucursal.setBackgroundResource(R.drawable.bg_badge_abierta);
        }

        //Iniciales del logo
        if (institucion != null && !institucion.isEmpty()) {
            String[] palabras = institucion.trim().split("\\s+");
            StringBuilder iniciales = new StringBuilder();
            for (int i = 0; i < Math.min(2, palabras.length); i++) {
                if (!palabras[i].isEmpty())
                    iniciales.append(palabras[i].charAt(0));
                }
                tvLogoInicial.setText(iniciales.toString());
            }

            // Logo desde Cloudinary (se pasa como extra desde el Intent)
            logoUrl = getIntent().getStringExtra("logo_url");
            if (logoUrl != null && !logoUrl.isEmpty() && ivLogoSucursal != null) {
                ivLogoSucursal.setVisibility(View.VISIBLE);
                tvLogoInicial.setVisibility(View.GONE);
                Glide.with(this)
                        .load(logoUrl)
                        .transform(new CircleCrop())
                        .into(ivLogoSucursal);
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            uid = (user != null) ? user.getUid() : "";
        }

        private void cargarDatosSucursal() {
            if (idSucursal == -1) return;
            api.getSucursalPorId(idSucursal).enqueue(new Callback<Sucursal>() {
                @Override
                public void onResponse(Call<Sucursal> call, Response<Sucursal> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Sucursal s = response.body();
                        runOnUiThread(() -> {
                            tvNombreSucursal.setText(s.getNombre());
                            tvDireccion.setText(s.getUbicacion());
                            if (s.getHoraApertura() != null && s.getHoraCierre() != null) {
                                String dias = s.getDiasAtencion() != null ? s.getDiasAtencion() : "Lun-Vie";
                                tvHorario.setText(dias + " " + s.getHoraApertura() + "-" + s.getHoraCierre());
                            }
                            if (s.getTelefono() != null && !s.getTelefono().isEmpty()) {
                                tvTelefono.setText(s.getTelefono());
                            }
                            
                            // Calcular y actualizar estado
                            String estado = calcularEstadoSucursal(s);
                            tvEstadoSucursal.setText(estado);
                            if ("Cerrado".equalsIgnoreCase(estado)) {
                                tvEstadoSucursal.setBackgroundResource(R.drawable.bg_badge_cerrada);
                            } else {
                                tvEstadoSucursal.setBackgroundResource(R.drawable.bg_badge_abierta);
                            }

                            if (s.getLogoUrl() != null && !s.getLogoUrl().isEmpty()) {
                                logoUrl = s.getLogoUrl();
                                ivLogoSucursal.setVisibility(View.VISIBLE);
                                tvLogoInicial.setVisibility(View.GONE);
                                Glide.with(PedirTurnoActivity.this)
                                        .load(s.getLogoUrl())
                                        .transform(new CircleCrop())
                                        .into(ivLogoSucursal);
                            }
                        });
                    }
                }

                @Override
                public void onFailure(Call<Sucursal> call, Throwable t) {}
            });
        }

        private String calcularEstadoSucursal(Sucursal s) {
            if ("cerrado".equalsIgnoreCase(s.getEstadoSucursal())) {
                return "Cerrado";
            }
            Calendar cal = Calendar.getInstance();
            int diaSemana = cal.get(Calendar.DAY_OF_WEEK);
            String[] diasMap = {"", "Dom", "Lun", "Mar", "Mie", "Jue", "Vie", "Sab"};
            String hoyAbrev = diasMap[diaSemana];
            
            String dias = s.getDiasAtencion() != null ? s.getDiasAtencion() : "Lun,Mar,Mie,Jue,Vie";
            String diasClean = dias.replace("é", "e").replace("á", "a").replace("ó", "o");
            
            boolean atiendeHoy = diasClean.toLowerCase().contains(hoyAbrev.toLowerCase());
            if (!atiendeHoy) {
                return "Cerrado";
            }
            
            if (s.getHoraApertura() == null || s.getHoraCierre() == null) {
                return "Abierto"; 
            }
            
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm", Locale.ROOT);
                String horaActualStr = sdf.format(cal.getTime());
                
                java.util.Date horaActual = sdf.parse(horaActualStr);
                java.util.Date horaApertura = sdf.parse(s.getHoraApertura());
                java.util.Date horaCierre = sdf.parse(s.getHoraCierre());
                
                if (horaActual.after(horaApertura) && horaActual.before(horaCierre)) {
                    return "Abierto";
                } else {
                    return "Cerrado";
                }
            } catch (Exception e) {
                return "Abierto";
            }
        }


        private void pedirPermisoNotificaciones () {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                            NOTIF_PERMISSION_CODE);
                }
            }
        }

        private void suscribirFCM () {
            if (uid.isEmpty()) return;
            FirebaseMessaging.getInstance().subscribeToTopic(uid)
                    .addOnSuccessListener(unused -> { /* ok */})
                    .addOnFailureListener(e -> { /* error */});
        }

        private void configurarRecyclerView () {
            adapter = new TramiteAdapter(tramitesList, this);
            rvTramites.setLayoutManager(new LinearLayoutManager(this));
            rvTramites.setAdapter(adapter);
            // Desactiva el scroll del RecyclerView (está dentro de NestedScrollView)
            rvTramites.setNestedScrollingEnabled(false);
        }

        //CARGAR TRAMITES
        private void cargarTramites () {
            if (idSucursal == -1) return;

            progressCargaTramites.setVisibility(View.VISIBLE);
            layoutError.setVisibility(View.GONE);
            rvTramites.setVisibility(View.GONE);

            api.getTramitesPorSucursal(idSucursal).enqueue(new Callback<List<Tramite>>() {
                @Override
                public void onResponse(Call<List<Tramite>> call, Response<List<Tramite>> response) {
                    progressCargaTramites.setVisibility(View.GONE);

                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                        tramitesList.clear();
                        tramitesList.addAll(response.body());
                        adapter.notifyDataSetChanged();

                        tvCantidadTramites.setText(tramitesList.size() + " disponibles");
                        rvTramites.setVisibility(View.VISIBLE);
                    } else {
                        mostrarError("No hay tramites disponibles para esta sucursal.");
                    }
                }

                @Override
                public void onFailure(Call<List<Tramite>> call, Throwable t) {
                    overlayLoading.setVisibility(View.GONE);
                    adapter.setItemCargando(posicionEnProceso, false);
                    mostrarError("Error de red: " + t.getMessage());
                }
            });

        }

        //CALLBACK DEL ADAPTER, SOLICITAR TURNO

        @Override
        public void onPedirTurno (Tramite tramite){
            // Validar si la sucursal está cerrada
            if ("Cerrado".equalsIgnoreCase(tvEstadoSucursal.getText().toString())) {
                Toast.makeText(this, "No puedes solicitar turno en una sucursal cerrada.", Toast.LENGTH_LONG).show();
                mostrarError("La sucursal está cerrada en este momento. No se permiten solicitudes.");
                return;
            }

            // Validar localmente si el usuario ya cuenta con un turno activo
            TurnoCacheManager cacheManager = new TurnoCacheManager(this);
            if (cacheManager.hayTurnoActivo()) {
                mostrarError("Ya tienes un turno activo en el sistema.");
                return;
            }

            if (uid == null || uid.isEmpty()) {
                // Fallback para pruebas locales si Firebase no está activo
                uid = "test_user_uid_123";
            }

            // Encontrar la posición del trámite para deshabilitar su botón
            posicionEnProceso = tramitesList.indexOf(tramite);
            adapter.setItemCargando(posicionEnProceso, true);
            overlayLoading.setVisibility(View.VISIBLE);

            PedirTurnoRequest request = new PedirTurnoRequest(uid, idSucursal, tramite.getId());

            api.postTurno(request).enqueue(new Callback<TurnoResponse>() {
                @Override
                public void onResponse(Call<TurnoResponse> call, Response<TurnoResponse> response) {
                    overlayLoading.setVisibility(View.GONE);
                    adapter.setItemCargando(posicionEnProceso, false);

                    if (response.isSuccessful() && response.body() != null) {
                        TurnoResponse turno = response.body();
                        
                        // Guardar turno activo en caché local
                        cacheManager.guardarTurnoActivo(turno, tramite.getNombre());

                        // Guardar en historial y accesos rápidos
                        HistorialManager historialManager = new HistorialManager(PedirTurnoActivity.this);
                        String fecha = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date());
                        TurnoHistorial turnoHistorial = new TurnoHistorial(
                                idSucursal,
                                nombreSucursal,
                                tramite.getNombre(),
                                fecha,
                                turno.getNumeroTurno(),
                                turno.getEstado(),
                                logoUrl
                        );
                        historialManager.guardarTurno(turnoHistorial);
                        turnoRegistradoConExito = true;

                        mostrarOverlayConfirmacion(
                                turno.getNumeroTurno(),
                                turno.getEstado(),
                                tramite.getNombre()
                        );
                    } else {
                        String mensajeError = "Error al registrar el turno.";
                        try {
                            if (response.errorBody() != null) {
                                String errorJson = response.errorBody().string();
                                if (errorJson.contains("\"error\"")) {
                                    org.json.JSONObject obj = new org.json.JSONObject(errorJson);
                                    mensajeError = obj.getString("error");
                                }
                            }
                        } catch (Exception e) {
                            // Usar mensaje por defecto si ocurre excepcion al decodificar
                        }
                        mostrarError(mensajeError);
                    }
                }

                @Override
                public void onFailure(Call<TurnoResponse> call, Throwable t) {
                    overlayLoading.setVisibility(View.GONE);
                    adapter.setItemCargando(posicionEnProceso, false);
                    mostrarError("Error de red: " + t.getMessage());
                }
            });
        }

//HELPERS DE UI

        private void mostrarOverlayConfirmacion (String numeroTurno, String estado, String
        nombreTramite){
            tvNumeroTurno.setText(numeroTurno);
            tvTramiteConfirmado.setText(nombreTramite);

            String estadoCap = estado.isEmpty() ? estado
                    : estado.substring(0, 1).toUpperCase() + estado.substring(1);
            tvEstadoTurno.setText(estadoCap);

            overlayTurno.setVisibility(View.VISIBLE);
        }

        private void mostrarError (String mensaje){
            tvErrorTramites.setText(mensaje);
            layoutError.setVisibility(View.VISIBLE);
            rvTramites.setVisibility(View.GONE);
        }

        @Override
        public void onBackPressed() {
            if (turnoRegistradoConExito) {
                regresarAMainYLimpiarPila();
            } else {
                super.onBackPressed();
            }
        }

        private void regresarAMainYLimpiarPila() {
            android.content.Intent intent = new android.content.Intent(PedirTurnoActivity.this, MainActivity.class);
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        }
    }
