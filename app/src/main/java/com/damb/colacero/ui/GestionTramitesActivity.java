package com.damb.colacero.ui;

import android.os.Bundle;
import android.text.TextUtils;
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
import com.damb.colacero.network.dto.Tramite;
import com.damb.colacero.viewmodel.TramiteViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * GestionTramitesActivity — pantalla CRUD de tipos de tramites.
 *
 * Flujo:
 *  - Al entrar, carga los tramites de la sucursal y las cajas (para el Spinner).
 *  - "Agregar" muestra el panel inline de creacion.
 *  - Cada item tiene botones para editar y eliminar (toggle queda para cuando la
 *    API soporte el campo estado en tramites).
 */
public class GestionTramitesActivity extends AppCompatActivity
        implements ItemTramiteAdapter.OnTramiteActionListener {

    // ID de la sucursal recibido del Intent del dashboard
    private int idSucursal;

    // Views generales
    private RecyclerView  rvTramites;
    private ProgressBar   progressBar;
    private LinearLayout  layoutError;
    private TextView      tvError;
    private TextView      tvContadorTramites;
    private Button        btnAgregar;

    // Panel inline: Crear tramite
    private LinearLayout panelCrear;
    private EditText     etNombre;
    private EditText     etPrefijo;
    private Spinner      spinnerCajasCrear;
    private Button       btnGuardarNuevo;
    private Button       btnCancelarNuevo;

    // Panel inline: Editar tramite
    private LinearLayout panelEditar;
    private EditText     etNombreEditar;
    private EditText     etPrefijoEditar;
    private Spinner      spinnerCajasEditar;
    private Button       btnGuardarEdicion;
    private Button       btnCancelarEdicion;

    // MVVM
    private TramiteViewModel    viewModel;
    private ItemTramiteAdapter  adapter;

    // Lista de cajas disponibles para mostrar en los Spinners
    private final List<Caja> listaCajas = new ArrayList<>();

    // Tramite que esta siendo editado actualmente
    private Tramite tramiteEnEdicion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_tramites);

        // El dashboard pasa el ID de la sucursal en el Intent
        idSucursal = getIntent().getIntExtra("id_sucursal", -1);

        viewModel = new ViewModelProvider(this).get(TramiteViewModel.class);

        bindViews();
        configurarToolbar();
        configurarRecyclerView();
        observarViewModel();
        configurarListeners();

        // Carga tramites y cajas de esta sucursal en paralelo
        viewModel.setSucursalYCargar(idSucursal);
    }

    // Vincula todas las vistas del layout con sus variables.
    private void bindViews() {
        rvTramites         = findViewById(R.id.rvTramites);
        progressBar        = findViewById(R.id.progressBarTramites);
        layoutError        = findViewById(R.id.layoutErrorTramites);
        tvError            = findViewById(R.id.tvErrorTramites);
        tvContadorTramites = findViewById(R.id.tvContadorTramites);
        btnAgregar         = findViewById(R.id.btnAgregarTramite);

        // Panel crear
        panelCrear         = findViewById(R.id.panelCrearTramite);
        etNombre           = findViewById(R.id.etNombreNuevaCaja);
        etPrefijo          = findViewById(R.id.etNuevoPrefijo);
        spinnerCajasCrear  = findViewById(R.id.spinnerCajas);
        btnGuardarNuevo    = findViewById(R.id.btnGuardarTramite);
        btnCancelarNuevo   = findViewById(R.id.btnCancelarTramite);

        // Panel editar
        panelEditar        = findViewById(R.id.panelEditarTramite);
        etNombreEditar     = findViewById(R.id.etNombreEditarTramite);
        etPrefijoEditar    = findViewById(R.id.etEditarPrefijo);
        spinnerCajasEditar = findViewById(R.id.spinnerCajasEditar);
        btnGuardarEdicion  = findViewById(R.id.btnGuardarEdicionTramite);
        btnCancelarEdicion = findViewById(R.id.btnCancelarEdicionTramite);
    }

    private void configurarToolbar() {
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void configurarRecyclerView() {
        adapter = new ItemTramiteAdapter(this);
        rvTramites.setLayoutManager(new LinearLayoutManager(this));
        rvTramites.setAdapter(adapter);
        rvTramites.setNestedScrollingEnabled(false);
    }

    // Observa los tres LiveData del ViewModel.
    private void observarViewModel() {

        // Lista de tramites
        viewModel.tramites.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    layoutError.setVisibility(View.GONE);
                    rvTramites.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    layoutError.setVisibility(View.GONE);
                    rvTramites.setVisibility(View.VISIBLE);
                    adapter.setTramites(resource.data);
                    int total = resource.data != null ? resource.data.size() : 0;
                    tvContadorTramites.setText(total + " tipos configurados");
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    rvTramites.setVisibility(View.GONE);
                    tvError.setText(resource.message);
                    layoutError.setVisibility(View.VISIBLE);
                    break;
            }
        });

        // Lista de cajas para los Spinners (crear y editar)
        viewModel.cajas.observe(this, resource -> {
            if (resource.isSuccess() && resource.data != null) {
                listaCajas.clear();
                listaCajas.addAll(resource.data);
                actualizarSpinners();
            }
        });

        // Resultado de crear o actualizar un tramite
        viewModel.resultadoOperacion.observe(this, resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case LOADING:
                    // Deshabilitar ambos botones guardar mientras se procesa
                    btnGuardarNuevo.setEnabled(false);
                    btnGuardarEdicion.setEnabled(false);
                    break;

                case SUCCESS:
                    btnGuardarNuevo.setEnabled(true);
                    btnGuardarEdicion.setEnabled(true);
                    ocultarPanelCrear();
                    ocultarPanelEditar();
                    Toast.makeText(this, "Tramite guardado correctamente", Toast.LENGTH_SHORT).show();
                    // Recarga la lista para reflejar el cambio
                    viewModel.cargarTramites();
                    break;

                case ERROR:
                    btnGuardarNuevo.setEnabled(true);
                    btnGuardarEdicion.setEnabled(true);
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });

        // Resultado de eliminar un tramite
        viewModel.resultadoEliminar.observe(this, resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case SUCCESS:
                    Toast.makeText(this, "Tramite eliminado", Toast.LENGTH_SHORT).show();
                    viewModel.cargarTramites();
                    break;

                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    break;

                default:
                    break;
            }
        });
    }

    private void configurarListeners() {
        // Boton principal "Agregar"
        btnAgregar.setOnClickListener(v -> mostrarPanelCrear());

        // Panel crear
        btnGuardarNuevo.setOnClickListener(v -> guardarNuevoTramite());
        btnCancelarNuevo.setOnClickListener(v -> ocultarPanelCrear());

        // Panel editar
        btnGuardarEdicion.setOnClickListener(v -> guardarEdicionTramite());
        btnCancelarEdicion.setOnClickListener(v -> ocultarPanelEditar());

        // Boton "Reintentar" en el estado de error
        Button btnReintentar = findViewById(R.id.btnReintentarTramites);
        if (btnReintentar != null) {
            btnReintentar.setOnClickListener(v -> viewModel.setSucursalYCargar(idSucursal));
        }
    }

    // Pobla ambos Spinners con la lista de cajas cargada del ViewModel.
    // Caja implementa toString() devolviendo su nombre, por lo que el
    // ArrayAdapter lo muestra directamente en el Spinner.
    private void actualizarSpinners() {
        ArrayAdapter<Caja> adapterCajas = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                listaCajas
        );
        adapterCajas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCajasCrear.setAdapter(adapterCajas);
        spinnerCajasEditar.setAdapter(adapterCajas);
    }

    // Devuelve el ID de la caja seleccionada en el Spinner dado,
    // o una lista vacia si no hay cajas disponibles.
    private List<Integer> obtenerIdsCajasSeleccionadas(Spinner spinner) {
        Object seleccion = spinner.getSelectedItem();
        if (seleccion instanceof Caja) {
            return Collections.singletonList(((Caja) seleccion).getId());
        }
        return new ArrayList<>();
    }

    // Muestra el panel de creacion y oculta el de edicion si estaba visible.
    private void mostrarPanelCrear() {
        etNombre.setText("");
        etPrefijo.setText("");
        panelCrear.setVisibility(View.VISIBLE);
        btnAgregar.setVisibility(View.GONE);
        ocultarPanelEditar();
        etNombre.requestFocus();
    }

    private void ocultarPanelCrear() {
        panelCrear.setVisibility(View.GONE);
        btnAgregar.setVisibility(View.VISIBLE);
    }

    private void guardarNuevoTramite() {
        String nombre  = etNombre.getText().toString().trim();
        String prefijo = etPrefijo.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("El nombre no puede estar vacio");
            etNombre.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(prefijo)) {
            etPrefijo.setError("El prefijo no puede estar vacio");
            etPrefijo.requestFocus();
            return;
        }
        if (prefijo.length() > 5) {
            etPrefijo.setError("El prefijo tiene maximo 5 letras");
            etPrefijo.requestFocus();
            return;
        }

        List<Integer> idsCajas = obtenerIdsCajasSeleccionadas(spinnerCajasCrear);
        viewModel.crearTramite(nombre, prefijo, idsCajas);
    }

    // Muestra el panel de edicion precargado con los datos del tramite
    // seleccionado y oculta el de creacion si estaba visible.
    private void mostrarPanelEditar(Tramite tramite) {
        tramiteEnEdicion = tramite;
        etNombreEditar.setText(tramite.getNombre());
        etPrefijoEditar.setText(tramite.getPrefijo());
        panelEditar.setVisibility(View.VISIBLE);
        ocultarPanelCrear();
        etNombreEditar.requestFocus();
    }

    private void ocultarPanelEditar() {
        panelEditar.setVisibility(View.GONE);
        tramiteEnEdicion = null;
    }

    private void guardarEdicionTramite() {
        if (tramiteEnEdicion == null) return;

        String nombre  = etNombreEditar.getText().toString().trim();
        String prefijo = etPrefijoEditar.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombreEditar.setError("El nombre no puede estar vacio");
            etNombreEditar.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(prefijo)) {
            etPrefijoEditar.setError("El prefijo no puede estar vacio");
            etPrefijoEditar.requestFocus();
            return;
        }
        if (prefijo.length() > 5) {
            etPrefijoEditar.setError("El prefijo tiene maximo 5 letras");
            etPrefijoEditar.requestFocus();
            return;
        }

        List<Integer> idsCajas = obtenerIdsCajasSeleccionadas(spinnerCajasEditar);
        viewModel.actualizarTramite(tramiteEnEdicion.getId(), nombre, prefijo, idsCajas);
    }

    // Callbacks del ItemTramiteAdapter

    @Override
    public void onToggleEstado(Tramite tramite) {
        // La API actual no soporta campo 'estado' en tramites.
        // Este callback existe para cuando el backend lo implemente.
        Toast.makeText(this, "Funcion pendiente de implementar en el backend", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onEditar(Tramite tramite) {
        mostrarPanelEditar(tramite);
    }

    @Override
    public void onEliminar(Tramite tramite) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar tramite")
                .setMessage("Esta seguro que desea eliminar \"" + tramite.getNombre() + "\"?\n"
                        + "Esta accion no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) ->
                        viewModel.eliminarTramite(tramite.getId()))
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
