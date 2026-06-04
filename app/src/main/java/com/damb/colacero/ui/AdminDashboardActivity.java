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
    private int    idSucursal = 1;
    private String nombreSucursal = "Banco Agricola - Suc. Santa Elena";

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
        tvSucursalNombre.setText(nombreSucursal);
        tvUltimaSincronizacion.setText("Ultima sincronizacion: Hace 2 minutos");

        // Estadisticas de placeholder — reemplazar con llamadas a la API
        tvTurnosHoy.setText("147");
        tvEmpleadosActivos.setText("24");
        tvTiempoPromedio.setText("18min");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Menu de gestion
    // ═══════════════════════════════════════════════════════════════════════════

    private void configurarMenuGestion() {
        // Define las opciones del menu usando iconos nativos de Android como placeholder
        // Reemplaza los iconos con tus propios drawables cuando los tengas
        List<GestionAdapter.GestionItem> items = Arrays.asList(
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
                // Tipos de Cajas
                Intent intentCajas = new Intent(this, GestionCajasActivity.class);
                intentCajas.putExtra("id_sucursal", idSucursal);
                startActivity(intentCajas);
                break;

            case 1:
                // Gestion de Tramites
                Intent intentTramites = new Intent(this, GestionTramitesActivity.class);
                intentTramites.putExtra("id_sucursal", idSucursal);
                startActivity(intentTramites);
                break;

            case 2:
                // Gestion de Empleados
                Intent intentEmpleados = new Intent(this, GestionEmpleadosActivity.class);
                intentEmpleados.putExtra("id_sucursal", idSucursal);
                startActivity(intentEmpleados);
                break;

            case 3:
                // Abrir la pantalla de reportes en tiempo real para la sucursal activa
                Intent intentReportes = new Intent(this, GestionReportesActivity.class);
                intentReportes.putExtra("id_sucursal", idSucursal);
                startActivity(intentReportes);
                break;
        }
    }
}
