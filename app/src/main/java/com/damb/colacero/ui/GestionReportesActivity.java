package com.damb.colacero.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.AfluenciaTramite;
import com.damb.colacero.network.dto.CajaEstado;
import com.damb.colacero.network.dto.DashboardReporteResponse;
import com.damb.colacero.network.dto.RendimientoEmpleado;
import com.damb.colacero.util.Resource;
import com.damb.colacero.viewmodel.ReporteViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Actividad que muestra los reportes en tiempo real para el administrador.
 */
public class GestionReportesActivity extends AppCompatActivity {

    private int idSucursal;

    // Elementos de la Toolbar y carga global
    private ImageButton btnBack;
    private ImageButton btnRefrescar;
    private ProgressBar progressBarGlobal;
    private TextView tvUltimaActualizacion;

    // KPIs
    private TextView tvKpiTurnosTotal;
    private TextView tvKpiEsperaPromedio;
    private TextView tvKpiCancelados;
    private TextView tvKpiEnEspera;

    // Seccion Afluencia
    private LinearLayout containerAfluenciaTramites;
    private ProgressBar progressTramites;
    private TextView tvSinDatosTramites;

    // Seccion Rendimiento Empleados
    private RecyclerView rvRendimientoEmpleados;
    private ProgressBar progressEmpleadosReporte;
    private TextView tvSinDatosEmpleados;
    private RendimientoEmpleadoAdapter rendimientoAdapter;

    // Seccion Estado de Cajas
    private GridLayout gridCajas;
    private ProgressBar progressCajas;
    private TextView tvSinCajas;

    // ViewModel
    private ReporteViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gestion_reportes_dashboard);

        // Obtener el id de sucursal enviado desde el AdminDashboard
        idSucursal = getIntent().getIntExtra("id_sucursal", 1);

        bindViews();
        configurarRecyclerView();
        configurarViewModel();
        configurarListeners();

        // Iniciar la primera carga
        cargarDatos();
    }

    /**
     * Enlaza los elementos de la interfaz de usuario.
     */
    private void bindViews() {
        btnBack = findViewById(R.id.btnBack);
        btnRefrescar = findViewById(R.id.btnRefrescar);
        progressBarGlobal = findViewById(R.id.progressBarGlobal);
        tvUltimaActualizacion = findViewById(R.id.tvUltimaActualizacion);

        // KPIs
        tvKpiTurnosTotal = findViewById(R.id.tvKpiTurnosTotal);
        tvKpiEsperaPromedio = findViewById(R.id.tvKpiEsperaPromedio);
        tvKpiCancelados = findViewById(R.id.tvKpiCancelados);
        tvKpiEnEspera = findViewById(R.id.tvKpiEnEspera);

        // Afluencia
        containerAfluenciaTramites = findViewById(R.id.containerAfluenciaTramites);
        progressTramites = findViewById(R.id.progressTramites);
        tvSinDatosTramites = findViewById(R.id.tvSinDatosTramites);

        // Rendimiento
        rvRendimientoEmpleados = findViewById(R.id.rvRendimientoEmpleados);
        progressEmpleadosReporte = findViewById(R.id.progressEmpleadosReporte);
        tvSinDatosEmpleados = findViewById(R.id.tvSinDatosEmpleados);

        // Cajas
        gridCajas = findViewById(R.id.gridCajas);
        progressCajas = findViewById(R.id.progressCajas);
        tvSinCajas = findViewById(R.id.tvSinCajas);

        // Cargar espera promedio inicial de SharedPreferences
        android.content.SharedPreferences prefs = getSharedPreferences("TiemposColaCero", MODE_PRIVATE);
        long promedio = prefs.getLong("promedioActual", 5);
        tvKpiEsperaPromedio.setText(promedio + " min");
    }

    /**
     * Configura el RecyclerView de empleados.
     */
    private void configurarRecyclerView() {
        rendimientoAdapter = new RendimientoEmpleadoAdapter();
        rvRendimientoEmpleados.setLayoutManager(new LinearLayoutManager(this));
        rvRendimientoEmpleados.setAdapter(rendimientoAdapter);
        rvRendimientoEmpleados.setNestedScrollingEnabled(false);
    }

    /**
     * Configura el ViewModel y observa sus cambios.
     */
    private void configurarViewModel() {
        viewModel = new ViewModelProvider(this).get(ReporteViewModel.class);

        viewModel.getReportesResult().observe(this, resource -> {
            if (resource == null) return;

            switch (resource.status) {
                case LOADING:
                    mostrarEstadoCargando();
                    break;
                case SUCCESS:
                    ocultarEstadoCargando();
                    if (resource.data != null) {
                        actualizarInterfaz(resource.data);
                    }
                    break;
                case ERROR:
                    ocultarEstadoCargando();
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    /**
     * Configura los oyentes de eventos.
     */
    private void configurarListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnRefrescar.setOnClickListener(v -> cargarDatos());
    }

    /**
     * Solicita la recarga de datos al ViewModel.
     */
    private void cargarDatos() {
        viewModel.cargarReportes(idSucursal);
    }

    /**
     * Muestra las barras de progreso mientras se descargan los datos.
     */
    private void mostrarEstadoCargando() {
        progressBarGlobal.setVisibility(View.VISIBLE);
        progressTramites.setVisibility(View.VISIBLE);
        progressEmpleadosReporte.setVisibility(View.VISIBLE);
        progressCajas.setVisibility(View.VISIBLE);
    }

    /**
     * Oculta las barras de progreso una vez finalizada la peticion.
     */
    private void ocultarEstadoCargando() {
        progressBarGlobal.setVisibility(View.GONE);
        progressTramites.setVisibility(View.GONE);
        progressEmpleadosReporte.setVisibility(View.GONE);
        progressCajas.setVisibility(View.GONE);
    }

    /**
     * Actualiza todos los componentes de la interfaz de usuario con los datos de respuesta.
     */
    private void actualizarInterfaz(DashboardReporteResponse data) {
        // 1. Mostrar fecha de ultima actualizacion
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String fechaActual = sdf.format(new Date());
        tvUltimaActualizacion.setText("Ultima actualizacion: " + fechaActual);

        // 2. Cargar KPIs (se carga espera promedio de SharedPreferences)
        if (data.getKpis() != null) {
            tvKpiTurnosTotal.setText(String.valueOf(data.getKpis().getTotalHoy()));
            tvKpiCancelados.setText(String.valueOf(data.getKpis().getCanceladosHoy()));
            tvKpiEnEspera.setText(String.valueOf(data.getKpis().getEnEsperaAhora()));
            
            android.content.SharedPreferences prefs = getSharedPreferences("TiemposColaCero", MODE_PRIVATE);
            long promedio = prefs.getLong("promedioActual", 5);
            tvKpiEsperaPromedio.setText(promedio + " min");
        }

        // 3. Renderizar seccion Afluencia
        renderizarAfluencia(data.getAfluenciaTramites());

        // 4. Renderizar seccion Rendimiento Empleados
        renderizarRendimiento(data.getRendimientoEmpleados());

        // 5. Renderizar seccion Estado de Cajas
        renderizarCajas(data.getCajasEstado());
    }

    /**
     * Construye las barras de progreso proporcionales de afluencia de tramites.
     */
    private void renderizarAfluencia(List<AfluenciaTramite> tramites) {
        containerAfluenciaTramites.removeAllViews();

        if (tramites == null || tramites.isEmpty()) {
            tvSinDatosTramites.setVisibility(View.VISIBLE);
            containerAfluenciaTramites.setVisibility(View.GONE);
            return;
        }

        tvSinDatosTramites.setVisibility(View.GONE);
        containerAfluenciaTramites.setVisibility(View.VISIBLE);

        // Encontrar el valor maximo para calcular proporciones
        int maxCantidad = 0;
        for (AfluenciaTramite t : tramites) {
            if (t.getCantidad() > maxCantidad) {
                maxCantidad = t.getCantidad();
            }
        }

        float density = getResources().getDisplayMetrics().density;
        int heightPx = (int) (8 * density);
        int marginPx = (int) (4 * density);

        for (AfluenciaTramite t : tramites) {
            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            itemLayout.setPadding(0, 0, 0, (int) (12 * density));

            // Fila de textos (nombre y cantidad)
            LinearLayout textLayout = new LinearLayout(this);
            textLayout.setOrientation(LinearLayout.HORIZONTAL);

            TextView tvNombre = new TextView(this);
            tvNombre.setText(t.getTramite());
            tvNombre.setTextColor(getResources().getColor(R.color.text_primary));
            tvNombre.setTextSize(13);
            tvNombre.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvCantidad = new TextView(this);
            tvCantidad.setText(String.valueOf(t.getCantidad()));
            tvCantidad.setTextColor(getResources().getColor(R.color.colacero_blue));
            tvCantidad.setTextSize(13);
            tvCantidad.setTypeface(null, Typeface.BOLD);

            textLayout.addView(tvNombre);
            textLayout.addView(tvCantidad);

            // Barra de progreso proporcional
            ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            pb.setMax(maxCantidad > 0 ? maxCantidad : 1);
            pb.setProgress(t.getCantidad());
            pb.setProgressTintList(ColorStateList.valueOf(getResources().getColor(R.color.colacero_blue)));

            LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, heightPx);
            pbParams.setMargins(0, marginPx, 0, 0);
            pb.setLayoutParams(pbParams);

            itemLayout.addView(textLayout);
            itemLayout.addView(pb);

            containerAfluenciaTramites.addView(itemLayout);
        }
    }

    /**
     * Carga los datos en el adaptador del RecyclerView de empleados.
     */
    private void renderizarRendimiento(List<RendimientoEmpleado> empleados) {
        if (empleados == null || empleados.isEmpty()) {
            tvSinDatosEmpleados.setVisibility(View.VISIBLE);
            rvRendimientoEmpleados.setVisibility(View.GONE);
        } else {
            tvSinDatosEmpleados.setVisibility(View.GONE);
            rvRendimientoEmpleados.setVisibility(View.VISIBLE);
            rendimientoAdapter.setData(empleados);
        }
    }

    /**
     * Dibuja dinamicamente las tarjetas de las cajas en el Grid.
     */
    private void renderizarCajas(List<CajaEstado> cajas) {
        gridCajas.removeAllViews();

        if (cajas == null || cajas.isEmpty()) {
            tvSinCajas.setVisibility(View.VISIBLE);
            gridCajas.setVisibility(View.GONE);
            return;
        }

        tvSinCajas.setVisibility(View.GONE);
        gridCajas.setVisibility(View.VISIBLE);

        float density = getResources().getDisplayMetrics().density;
        int paddingPx = (int) (12 * density);
        int marginPx = (int) (6 * density);

        for (CajaEstado caja : cajas) {
            CardView card = new CardView(this);
            card.setRadius(12 * density);
            card.setCardElevation(2 * density);

            // Configuracion de grid para 2 columnas
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)
            );
            params.setMargins(marginPx, marginPx, marginPx, marginPx);
            params.width = 0;
            card.setLayoutParams(params);

            // Contenedor interno
            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);

            // Nombre de caja
            TextView tvNombre = new TextView(this);
            tvNombre.setText(caja.getNombre());
            tvNombre.setTextSize(14);
            tvNombre.setTypeface(null, Typeface.BOLD);

            // Etiqueta de estado
            TextView tvEstado = new TextView(this);
            tvEstado.setTextSize(11);
            tvEstado.setAllCaps(true);

            // Numero de turno actual
            TextView tvTurno = new TextView(this);
            tvTurno.setTextSize(20);
            tvTurno.setTypeface(null, Typeface.BOLD);

            LinearLayout.LayoutParams turnoParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            turnoParams.setMargins(0, (int) (6 * density), 0, 0);
            tvTurno.setLayoutParams(turnoParams);

            // Establecer colores segun el estado en vivo de la caja
            int colorFondo;
            int colorTextoPrincipal;
            int colorTextoSecundario = Color.parseColor("#CCFFFFFF"); // Blanco con opacidad

            if (!"ACTIVA".equalsIgnoreCase(caja.getEstado())) {
                // Caja Inactiva (Plomo/Gris)
                colorFondo = getResources().getColor(R.color.background_gray);
                colorTextoPrincipal = getResources().getColor(R.color.text_hint);
                colorTextoSecundario = getResources().getColor(R.color.text_hint);
                tvEstado.setText("Inactiva");
                tvTurno.setText("--");
            } else if (caja.getTurnoActivo() != null) {
                // Caja Atendiendo (Verde)
                colorFondo = getResources().getColor(R.color.estado_abierta);
                colorTextoPrincipal = getResources().getColor(R.color.white);
                tvEstado.setText("Atendiendo");
                tvTurno.setText(caja.getTurnoActivo());
            } else {
                // Caja Disponible (Azul)
                colorFondo = getResources().getColor(R.color.colacero_blue);
                colorTextoPrincipal = getResources().getColor(R.color.white);
                tvEstado.setText("Disponible");
                tvTurno.setText("Libre");
            }

            card.setCardBackgroundColor(colorFondo);
            tvNombre.setTextColor(colorTextoPrincipal);
            tvEstado.setTextColor(colorTextoSecundario);
            tvTurno.setTextColor(colorTextoPrincipal);

            content.addView(tvNombre);
            content.addView(tvEstado);
            content.addView(tvTurno);
            card.addView(content);

            gridCajas.addView(card);
        }
    }
}
