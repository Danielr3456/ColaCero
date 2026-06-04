package com.damb.colacero.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.Caja;
import com.damb.colacero.network.dto.Empleado;
import com.damb.colacero.repository.CajaRepository;
import com.damb.colacero.util.Resource;
import com.damb.colacero.viewmodel.EmpleadoViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity para gestionar los empleados de una sucursal.
 * Permite crear, editar, alternar estado (activo/inactivo) y eliminar (logico) empleados.
 */
public class GestionEmpleadosActivity extends AppCompatActivity
        implements EmpleadoAdapter.OnEmpleadoActionListener {

    private int idSucursal;

    // Views
    private RecyclerView rvEmpleados;
    private ProgressBar progressBar;
    private LinearLayout layoutError;
    private TextView tvError;
    private TextView tvContadorEmpleados;
    private Button btnAgregar;

    // Panel Crear
    private LinearLayout panelCrear;
    private EditText etNombreNuevo;
    private EditText etEmailNuevo;
    private Spinner spinnerCajasNuevo;
    private Button btnGuardarNuevo;
    private Button btnCancelarNuevo;

    // Panel Editar
    private LinearLayout panelEditar;
    private EditText etNombreEditar;
    private Spinner spinnerCajasEditar;
    private Button btnGuardarEdicion;
    private Button btnCancelarEdicion;

    // MVVM
    private EmpleadoViewModel viewModel;
    private EmpleadoAdapter adapter;

    // Empleado que se edita actualmente
    private Empleado empleadoEnEdicion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_empleados);

        idSucursal = getIntent().getIntExtra("id_sucursal", 1);
        viewModel = new ViewModelProvider(this).get(EmpleadoViewModel.class);

        bindViews();
        configurarToolbar();
        configurarRecyclerView();
        observarViewModel();
        configurarListeners();
        cargarCajasParaSpinner();

        viewModel.setSucursalYCargar(idSucursal);
    }

    private void bindViews() {
        rvEmpleados = findViewById(R.id.rvEmpleados);
        progressBar = findViewById(R.id.progressBarEmpleados);
        layoutError = findViewById(R.id.layoutErrorEmpleados);
        tvError = findViewById(R.id.tvErrorEmpleados);
        tvContadorEmpleados = findViewById(R.id.tvContadorEmpleados);
        btnAgregar = findViewById(R.id.btnAgregarEmpleado);

        // Panel Crear
        panelCrear = findViewById(R.id.panelCrearEmpleado);
        etNombreNuevo = findViewById(R.id.etNombreNuevoEmpleado);
        etEmailNuevo = findViewById(R.id.etEmailNuevoEmpleado);
        spinnerCajasNuevo = findViewById(R.id.spinnerCajasNuevo);
        btnGuardarNuevo = findViewById(R.id.btnGuardarNuevoEmpleado);
        btnCancelarNuevo = findViewById(R.id.btnCancelarNuevoEmpleado);

        // Panel Editar
        panelEditar = findViewById(R.id.panelEditarEmpleado);
        etNombreEditar = findViewById(R.id.etNombreEditarEmpleado);
        spinnerCajasEditar = findViewById(R.id.spinnerCajasEditar);
        btnGuardarEdicion = findViewById(R.id.btnGuardarEdicionEmpleado);
        btnCancelarEdicion = findViewById(R.id.btnCancelarEdicionEmpleado);
    }

    private void configurarToolbar() {
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void configurarRecyclerView() {
        adapter = new EmpleadoAdapter(this);
        rvEmpleados.setLayoutManager(new LinearLayoutManager(this));
        rvEmpleados.setAdapter(adapter);
        rvEmpleados.setNestedScrollingEnabled(false);
    }

    private void observarViewModel() {
        viewModel.empleados.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    layoutError.setVisibility(View.GONE);
                    rvEmpleados.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    layoutError.setVisibility(View.GONE);
                    rvEmpleados.setVisibility(View.VISIBLE);
                    adapter.setEmpleados(resource.data);
                    int total = resource.data != null ? resource.data.size() : 0;
                    tvContadorEmpleados.setText(total + " empleados registrados");
                    break;
                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    rvEmpleados.setVisibility(View.GONE);
                    tvError.setText(resource.message);
                    layoutError.setVisibility(View.VISIBLE);
                    break;
            }
        });

        viewModel.resultadoOperacion.observe(this, resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case LOADING:
                    btnGuardarNuevo.setEnabled(false);
                    btnGuardarEdicion.setEnabled(false);
                    break;
                case SUCCESS:
                    btnGuardarNuevo.setEnabled(true);
                    btnGuardarEdicion.setEnabled(true);
                    ocultarPanelCrear();
                    ocultarPanelEditar();
                    Toast.makeText(this, "Guardado correctamente", Toast.LENGTH_SHORT).show();
                    viewModel.cargarEmpleados();
                    break;
                case ERROR:
                    btnGuardarNuevo.setEnabled(true);
                    btnGuardarEdicion.setEnabled(true);
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });

        viewModel.resultadoEliminar.observe(this, resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case SUCCESS:
                    Toast.makeText(this, "Empleado eliminado", Toast.LENGTH_SHORT).show();
                    viewModel.cargarEmpleados();
                    break;
                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void configurarListeners() {
        btnAgregar.setOnClickListener(v -> mostrarPanelCrear());
        btnGuardarNuevo.setOnClickListener(v -> guardarNuevoEmpleado());
        btnCancelarNuevo.setOnClickListener(v -> ocultarPanelCrear());

        btnGuardarEdicion.setOnClickListener(v -> guardarEdicionEmpleado());
        btnCancelarEdicion.setOnClickListener(v -> ocultarPanelEditar());

        Button btnReintentar = findViewById(R.id.btnReintentarEmpleados);
        if (btnReintentar != null) {
            btnReintentar.setOnClickListener(v -> viewModel.cargarEmpleados());
        }
    }

    private void cargarCajasParaSpinner() {
        CajaRepository.getInstance().getCajasPorSucursal(idSucursal).observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS) {
                List<Caja> listaCajas = new ArrayList<>();
                Caja ninguna = new Caja();
                ninguna.setId(-1);
                ninguna.setNombre("Ninguna");
                listaCajas.add(ninguna);

                if (resource.data != null) {
                    for (Caja caja : resource.data) {
                        if ("ACTIVA".equalsIgnoreCase(caja.getEstado())) {
                            listaCajas.add(caja);
                        }
                    }
                }

                ArrayAdapter<Caja> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaCajas);
                adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCajasNuevo.setAdapter(adapterSpinner);
                spinnerCajasEditar.setAdapter(adapterSpinner);
            }
        });
    }

    private void mostrarPanelCrear() {
        etNombreNuevo.setText("");
        etEmailNuevo.setText("");
        if (spinnerCajasNuevo.getCount() > 0) spinnerCajasNuevo.setSelection(0);
        panelCrear.setVisibility(View.VISIBLE);
        btnAgregar.setVisibility(View.GONE);
        ocultarPanelEditar();
        etNombreNuevo.requestFocus();
    }

    private void ocultarPanelCrear() {
        panelCrear.setVisibility(View.GONE);
        btnAgregar.setVisibility(View.VISIBLE);
    }

    private void guardarNuevoEmpleado() {
        String nombre = etNombreNuevo.getText().toString().trim();
        String email = etEmailNuevo.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombreNuevo.setError("El nombre no puede estar vacío");
            etNombreNuevo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmailNuevo.setError("El correo no puede estar vacío");
            etEmailNuevo.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailNuevo.setError("Formato de correo inválido");
            etEmailNuevo.requestFocus();
            return;
        }

        Caja cajaSeleccionada = (Caja) spinnerCajasNuevo.getSelectedItem();
        Integer idCaja = (cajaSeleccionada != null && cajaSeleccionada.getId() != -1) ? cajaSeleccionada.getId() : null;

        viewModel.crearEmpleado(nombre, email, idCaja);
    }

    private void mostrarPanelEditar(Empleado empleado) {
        empleadoEnEdicion = empleado;
        etNombreEditar.setText(empleado.getNombre());
        seleccionarCajaEnSpinner(spinnerCajasEditar, empleado.getIdCaja());

        panelEditar.setVisibility(View.VISIBLE);
        ocultarPanelCrear();
        etNombreEditar.requestFocus();
    }

    private void ocultarPanelEditar() {
        panelEditar.setVisibility(View.GONE);
        empleadoEnEdicion = null;
    }

    private void guardarEdicionEmpleado() {
        if (empleadoEnEdicion == null) return;

        String nombre = etNombreEditar.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombreEditar.setError("El nombre no puede estar vacío");
            etNombreEditar.requestFocus();
            return;
        }

        Caja cajaSeleccionada = (Caja) spinnerCajasEditar.getSelectedItem();
        Integer idCaja = (cajaSeleccionada != null && cajaSeleccionada.getId() != -1) ? cajaSeleccionada.getId() : null;

        viewModel.actualizarEmpleado(
                empleadoEnEdicion.getFirebaseUid(),
                nombre,
                empleadoEnEdicion.getEmail(),
                idCaja,
                empleadoEnEdicion.getEstado()
        );
    }

    private void seleccionarCajaEnSpinner(Spinner spinner, Integer idCaja) {
        if (idCaja == null) {
            spinner.setSelection(0);
            return;
        }
        for (int i = 0; i < spinner.getCount(); i++) {
            Caja caja = (Caja) spinner.getItemAtPosition(i);
            if (caja.getId() == idCaja) {
                spinner.setSelection(i);
                return;
            }
        }
        spinner.setSelection(0);
    }

    @Override
    public void onToggleEstado(Empleado empleado) {
        String nuevoEstado = "ACTIVO".equalsIgnoreCase(empleado.getEstado()) ? "INACTIVO" : "ACTIVO";
        viewModel.actualizarEmpleado(
                empleado.getFirebaseUid(),
                empleado.getNombre(),
                empleado.getEmail(),
                empleado.getIdCaja(),
                nuevoEstado
        );
    }

    @Override
    public void onEditar(Empleado empleado) {
        mostrarPanelEditar(empleado);
    }

    @Override
    public void onEliminar(Empleado empleado) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar empleado")
                .setMessage("¿Está seguro que desea eliminar a " + empleado.getNombre() + "? Esto deshabilitará su cuenta de manera permanente.")
                .setPositiveButton("Eliminar", (dialog, which) -> viewModel.eliminarEmpleado(empleado.getFirebaseUid()))
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
