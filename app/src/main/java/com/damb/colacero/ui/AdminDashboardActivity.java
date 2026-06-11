package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.repository.AuthRepository;
import com.damb.colacero.util.SessionManager;

import java.util.Arrays;
import java.util.List;

/**
 * AdminDashboardActivity — pantalla principal del administrador.
 *
 * Muestra estadisticas de la sucursal y el menu de gestion del sistema.
 * Cada opcion del menu navega a su Activity correspondiente.
 */
public class AdminDashboardActivity extends AppCompatActivity
        implements GestionAdapter.OnGestionItemClickListener {

    // ID de la sucursal del admin (viene del proceso de login)
    private int    idSucursal;
    private String nombreSucursal;

    // ─── Views ────────────────────────────────────────────────────────────────
    private RecyclerView    rvGestion;
    private TextView        tvSucursalNombre;
    private TextView        tvUltimaSincronizacion;
    private ImageButton     btnLogout;

    // Estadisticas (se actualizaran desde la API en una version futura)
    private TextView tvTurnosHoy;
    private TextView tvEmpleadosActivos;
    private TextView tvTiempoPromedio;

    // Adapter
    private GestionAdapter gestionAdapter;

    // Lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_dashboard);

        // Recibe datos del Intent (login)
        idSucursal    = getIntent().getIntExtra("id_sucursal", 1);
        nombreSucursal= getIntent().getStringExtra("nombre_sucursal") != null
                ? getIntent().getStringExtra("nombre_sucursal")
                : nombreSucursal;

        bindViews();
        configurarDatosEstaticos();
        configurarMenuGestion();
        configurarListeners();
    }

    // Inicializacion

    private void bindViews() {
        rvGestion             = findViewById(R.id.rvGestion);
        tvSucursalNombre      = findViewById(R.id.tvSucursalNombre);
        tvUltimaSincronizacion= findViewById(R.id.tvUltimaSincronizacion);
        btnLogout             = findViewById(R.id.btnLogout);

        tvTurnosHoy           = findViewById(R.id.tvTurnosHoy);
        tvEmpleadosActivos    = findViewById(R.id.tvEmpleadosActivos);
        tvTiempoPromedio      = findViewById(R.id.tvTiempoPromedio);
    }

    private void configurarDatosEstaticos() {
        tvSucursalNombre.setText("Cargando...");
        com.damb.colacero.RetrofitClient.getInstance().getApiService().getSucursalPorId(idSucursal)
                .enqueue(new retrofit2.Callback<com.damb.colacero.network.dto.Sucursal>() {
            @Override
            public void onResponse(retrofit2.Call<com.damb.colacero.network.dto.Sucursal> call,
                                   retrofit2.Response<com.damb.colacero.network.dto.Sucursal> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String nombre = response.body().getNombre();
                    runOnUiThread(() -> tvSucursalNombre.setText(nombre));
                } else {
                    runOnUiThread(() -> tvSucursalNombre.setText(nombreSucursal));
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.damb.colacero.network.dto.Sucursal> call, Throwable t) {
                runOnUiThread(() -> tvSucursalNombre.setText(nombreSucursal));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEstadisticasReales();
    }

    /**
     * Consulta el backend y SharedPreferences para cargar las metricas reales.
     */
    private void cargarEstadisticasReales() {
        // 1. Obtener la hora actual para la sincronizacion
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault());
        tvUltimaSincronizacion.setText("Ultima sincronizacion: " + sdf.format(new java.util.Date()));

        // 2. Tiempo promedio guardado localmente por la atencion de los empleados
        android.content.SharedPreferences prefs = getSharedPreferences("TiemposColaCero", MODE_PRIVATE);
        long promedio = prefs.getLong("promedioActual", 5);
        tvTiempoPromedio.setText(promedio + " min");

        // 3. Consultar los demas KPIs (Turnos atendidos hoy y Empleados activos)
        com.damb.colacero.repository.ReporteRepository.getInstance().getReportesSucursal(idSucursal)
                .observe(this, resource -> {
                    if (resource == null || resource.status != com.damb.colacero.util.Resource.Status.SUCCESS || resource.data == null) {
                        return;
                    }

                    // Contador de empleados activos de los KPIs
                    if (resource.data.getKpis() != null) {
                        tvEmpleadosActivos.setText(String.valueOf(resource.data.getKpis().getEmpleadosActivos()));
                    }

                    // Sumamos los turnos atendidos por todos los empleados hoy
                    int totalAtendidos = 0;
                    if (resource.data.getRendimientoEmpleados() != null) {
                        for (com.damb.colacero.network.dto.RendimientoEmpleado emp : resource.data.getRendimientoEmpleados()) {
                            totalAtendidos += emp.getTurnosAtendidos();
                        }
                    }
                    tvTurnosHoy.setText(String.valueOf(totalAtendidos));
                });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Menu de gestion
    // ═══════════════════════════════════════════════════════════════════════════

    private void configurarMenuGestion() {
        // Define las opciones del menu usando iconos nativos de Android como placeholder
        // Reemplaza los iconos con tus propios drawables cuando los tengas
        List<GestionAdapter.GestionItem> items = Arrays.asList(
                new GestionAdapter.GestionItem(
                        "Editar Sucursal",
                        "Horario, días y logo de tu sucursal",
                        R.drawable.edit,
                        R.color.accent_bg_4
                ),
                new GestionAdapter.GestionItem(
                        "Tipos de Cajas",
                        "Gestionar tipos de cajas y modulos",
                        R.drawable.caja_icon,
                        R.color.accent_bg_0
                ),
                new GestionAdapter.GestionItem(
                        "Asignacion de Tramites",
                        "Asignar letras de turnos a cajas",
                        R.drawable.tramite_icon,
                        R.color.accent_bg_1
                ),
                new GestionAdapter.GestionItem(
                        "Gestion de Empleados",
                        "Crear, editar y asignar empleados",
                        R.drawable.empleado_icon,
                        R.color.accent_bg_2
                ),
                new GestionAdapter.GestionItem(
                        "Reportes",
                        "Estadisticas y reportes generales",
                        R.drawable.reporte_icon,
                        R.color.accent_bg_3
                )
        );

        gestionAdapter = new GestionAdapter(items, this);
        rvGestion.setLayoutManager(new LinearLayoutManager(this));
        rvGestion.setAdapter(gestionAdapter);
        rvGestion.setNestedScrollingEnabled(false);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Listeners
    // ═══════════════════════════════════════════════════════════════════════════

    private void configurarListeners() {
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

    // ═══════════════════════════════════════════════════════════════════════════
    // Callback del GestionAdapter
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    public void onItemClick(int posicion) {
        switch (posicion) {
            case 0:
                // Editar Sucursal
                Intent intentEditar = new Intent(this, EditarSucursalActivity.class);
                intentEditar.putExtra("id_sucursal", idSucursal);
                startActivity(intentEditar);
                break;

            case 1:
                // Tipos de Cajas
                Intent intentCajas = new Intent(this, GestionCajasActivity.class);
                intentCajas.putExtra("id_sucursal", idSucursal);
                startActivity(intentCajas);
                break;

            case 2:
                // Gestion de Tramites
                Intent intentTramites = new Intent(this, GestionTramitesActivity.class);
                intentTramites.putExtra("id_sucursal", idSucursal);
                startActivity(intentTramites);
                break;

            case 3:
                // Gestion de Empleados
                Intent intentEmpleados = new Intent(this, GestionEmpleadosActivity.class);
                intentEmpleados.putExtra("id_sucursal", idSucursal);
                startActivity(intentEmpleados);
                break;

            case 4:
                // Abrir la pantalla de reportes en tiempo real para la sucursal activa
                Intent intentReportes = new Intent(this, GestionReportesActivity.class);
                intentReportes.putExtra("id_sucursal", idSucursal);
                startActivity(intentReportes);
                break;
        }
    }
}
