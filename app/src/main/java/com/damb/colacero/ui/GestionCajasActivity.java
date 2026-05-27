package com.damb.colacero.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.Caja;
import com.damb.colacero.viewmodel.CajaViewModel;

/**
 * GestionCajasActivity — pantalla CRUD de tipos de cajas.
 *
 * Flujo:
 *  - Al entrar carga la lista de cajas desde la API
 *  - Boton "Agregar" muestra un panel inline (CardView) para crear una caja
 *  - Cada item tiene botones: toggle estado, editar (abre panel edicion) y eliminar
 */
public class GestionCajasActivity extends AppCompatActivity
        implements CajaAdapter.OnCajaActionListener {

    // ID de la sucursal que viene del Intent del dashboard
    private int idSucursal;

    //Views
    private RecyclerView   rvCajas;
    private ProgressBar    progressBar;
    private LinearLayout   layoutError;
    private TextView       tvError;
    private TextView       tvContadorCajas;

    // Panel de creacion inline
    private LinearLayout   panelCrear;
    private EditText       etNuevaCaja;
    private Button         btnGuardarNueva;
    private Button         btnCancelarNueva;

    // Panel de edicion inline
    private LinearLayout   panelEditar;
    private EditText       etEditarCaja;
    private Button         btnGuardarEdicion;
    private Button         btnCancelarEdicion;

    private Button         btnAgregar;

    // MVVM
    private CajaViewModel viewModel;
    private CajaAdapter   adapter;

    // Caja que se esta editando actualmente
    private Caja cajaEnEdicion;

    // Lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gestion_cajas_layout);

        // Recibe el id de sucursal del dashboard (default 1 si no viene)
        idSucursal = getIntent().getIntExtra("id_sucursal", 1);

        viewModel = new ViewModelProvider(this).get(CajaViewModel.class);

        bindViews();
        configurarToolbar();
        configurarRecyclerView();
        observarViewModel();
        configurarListeners();
    }

    // Inicializacion

    private void bindViews() {
        rvCajas           = findViewById(R.id.rvCajas);
        progressBar       = findViewById(R.id.progressBarCajas);
        layoutError       = findViewById(R.id.layoutErrorCajas);
        tvError           = findViewById(R.id.tvErrorCajas);
        tvContadorCajas   = findViewById(R.id.tvContadorCajas);
        btnAgregar        = findViewById(R.id.btnAgregarCaja);

        // Panel crear
        panelCrear        = findViewById(R.id.panelCrearCaja);
        etNuevaCaja       = findViewById(R.id.etNombreNuevaCaja);
        btnGuardarNueva   = findViewById(R.id.btnGuardarNuevaCaja);
        btnCancelarNueva  = findViewById(R.id.btnCancelarNuevaCaja);

        // Panel editar
        panelEditar       = findViewById(R.id.panelEditarCaja);
        etEditarCaja      = findViewById(R.id.etNombreEditarCaja);
        btnGuardarEdicion = findViewById(R.id.btnGuardarEdicion);
        btnCancelarEdicion= findViewById(R.id.btnCancelarEdicion);
    }

    private void configurarToolbar() {
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void configurarRecyclerView() {
        adapter = new CajaAdapter(this);
        rvCajas.setLayoutManager(new LinearLayoutManager(this));
        rvCajas.setAdapter(adapter);
        rvCajas.setNestedScrollingEnabled(false);
    }

    // Observar ViewModel

    private void observarViewModel() {
        // Lista de cajas
        viewModel.cajas.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    layoutError.setVisibility(View.GONE);
                    rvCajas.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    layoutError.setVisibility(View.GONE);
                    rvCajas.setVisibility(View.VISIBLE);
                    adapter.setCajas(resource.data);
                    int total = resource.data != null ? resource.data.size() : 0;
                    tvContadorCajas.setText(total + " tipos configurados");
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    rvCajas.setVisibility(View.GONE);
                    tvError.setText(resource.message);
                    layoutError.setVisibility(View.VISIBLE);
                    break;
            }
        });

        // Resultado de crear / actualizar / cambiar estado
        viewModel.resultadoOperacion.observe(this, resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case LOADING:
                    btnGuardarNueva.setEnabled(false);
                    btnGuardarEdicion.setEnabled(false);
                    break;

                case SUCCESS:
                    btnGuardarNueva.setEnabled(true);
                    btnGuardarEdicion.setEnabled(true);
                    ocultarPanelCrear();
                    ocultarPanelEditar();
                    Toast.makeText(this, "Guardado correctamente", Toast.LENGTH_SHORT).show();
                    viewModel.cargarCajas(); // refresca la lista
                    break;

                case ERROR:
                    btnGuardarNueva.setEnabled(true);
                    btnGuardarEdicion.setEnabled(true);
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });

        // Resultado de eliminar
        viewModel.resultadoEliminar.observe(this, resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case SUCCESS:
                    Toast.makeText(this, "Caja eliminada", Toast.LENGTH_SHORT).show();
                    viewModel.cargarCajas();
                    break;

                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    break;

                default:
                    break;
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Listeners
    // ═══════════════════════════════════════════════════════════════════════════

    private void configurarListeners() {
        // Boton principal Agregar
        btnAgregar.setOnClickListener(v -> mostrarPanelCrear());

        // Panel crear
        btnGuardarNueva.setOnClickListener(v -> guardarNuevaCaja());
        btnCancelarNueva.setOnClickListener(v -> ocultarPanelCrear());

        // Panel editar
        btnGuardarEdicion.setOnClickListener(v -> guardarEdicionCaja());
        btnCancelarEdicion.setOnClickListener(v -> ocultarPanelEditar());

        // Boton reintentar en estado de error
        Button btnReintentar = findViewById(R.id.btnReintentarCajas);
        if (btnReintentar != null) {
            btnReintentar.setOnClickListener(v -> viewModel.cargarCajas());
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Logica del panel Crear
    // ═══════════════════════════════════════════════════════════════════════════

    private void mostrarPanelCrear() {
        etNuevaCaja.setText("");
        panelCrear.setVisibility(View.VISIBLE);
        btnAgregar.setVisibility(View.GONE);
        ocultarPanelEditar();
        etNuevaCaja.requestFocus();
    }

    private void ocultarPanelCrear() {
        panelCrear.setVisibility(View.GONE);
        btnAgregar.setVisibility(View.VISIBLE);
    }

    private void guardarNuevaCaja() {
        String nombre = etNuevaCaja.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNuevaCaja.setError("El nombre no puede estar vacio");
            etNuevaCaja.requestFocus();
            return;
        }

        // numero_caja se deriva del nombre ingresado (ej. "5" si el admin escribe "5")
        // Si el admin escribe un texto libre, se usa el proximo numero disponible
        int numeroCaja;
        try {
            numeroCaja = Integer.parseInt(nombre);
        } catch (NumberFormatException e) {
            // Si no es un numero se usa el size + 1 como siguiente numero
            numeroCaja = adapter.getCajas().size() + 1;
        }

        viewModel.crearCaja(numeroCaja, idSucursal);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Logica del panel Editar
    // ═══════════════════════════════════════════════════════════════════════════

    private void mostrarPanelEditar(Caja caja) {
        cajaEnEdicion = caja;
        etEditarCaja.setText(String.valueOf(caja.getNumeroCaja()));
        panelEditar.setVisibility(View.VISIBLE);
        ocultarPanelCrear();
        etEditarCaja.requestFocus();
    }

    private void ocultarPanelEditar() {
        panelEditar.setVisibility(View.GONE);
        cajaEnEdicion = null;
    }

    private void guardarEdicionCaja() {
        if (cajaEnEdicion == null) return;

        String nombre = etEditarCaja.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etEditarCaja.setError("El nombre no puede estar vacio");
            etEditarCaja.requestFocus();
            return;
        }

        int nuevoNumero;
        try {
            nuevoNumero = Integer.parseInt(nombre);
        } catch (NumberFormatException e) {
            etEditarCaja.setError("Debe ser un numero de caja valido");
            return;
        }

        viewModel.actualizarCaja(
                cajaEnEdicion.getId(),
                nuevoNumero,
                cajaEnEdicion.getIdSucursal(),
                cajaEnEdicion.getEstado()
        );
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Callbacks del Adapter
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    public void onToggleEstado(Caja caja) {
        String nuevoEstado = "ACTIVA".equalsIgnoreCase(caja.getEstado()) ? "INACTIVA" : "ACTIVA";
        viewModel.cambiarEstado(caja.getId(), caja.getNumeroCaja(), caja.getIdSucursal(), nuevoEstado);
    }

    @Override
    public void onEditar(Caja caja) {
        mostrarPanelEditar(caja);
    }

    @Override
    public void onEliminar(Caja caja) {
        // Confirmacion antes de eliminar
        new AlertDialog.Builder(this)
                .setTitle("Eliminar caja")
                .setMessage("Esta seguro que desea eliminar la Caja " + caja.getNumeroCaja() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> viewModel.eliminarCaja(caja.getId()))
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
