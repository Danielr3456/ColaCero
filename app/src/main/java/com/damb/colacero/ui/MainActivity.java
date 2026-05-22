package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.Sucursal;
import com.damb.colacero.viewmodel.SucursalViewModel;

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

    // ─── Views ────────────────────────────────────────────────────────────────
    private RecyclerView  rvSucursales;
    private ProgressBar   progressBar;
    private LinearLayout  layoutError;
    private TextView      tvError;
    private Button        btnReintentar;
    private TextView      tvSaludo;

    // ─── MVVM ─────────────────────────────────────────────────────────────────
    private SucursalViewModel viewModel;
    private SucursalAdapter   adapter;

    // ═══════════════════════════════════════════════════════════════════════════
    // Lifecycle
    // ═══════════════════════════════════════════════════════════════════════════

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

    // ═══════════════════════════════════════════════════════════════════════════
    // Inicialización
    // ═══════════════════════════════════════════════════════════════════════════

    private void bindViews() {
        rvSucursales  = findViewById(R.id.rvSucursales);   // añadir este ID en activity_main.xml
        progressBar   = findViewById(R.id.progressBar);    // añadir en activity_main.xml
        layoutError   = findViewById(R.id.layoutError);    // añadir en activity_main.xml
        tvError       = findViewById(R.id.tvError);        // añadir en activity_main.xml
        btnReintentar = findViewById(R.id.btnReintentar);  // añadir en activity_main.xml
        tvSaludo      = findViewById(R.id.tvSaludo);
    }

    private void configurarRecyclerView() {
        adapter = new SucursalAdapter(this);
        rvSucursales.setLayoutManager(new LinearLayoutManager(this));
        rvSucursales.setAdapter(adapter);
        rvSucursales.setNestedScrollingEnabled(false);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Observar ViewModel
    // ═══════════════════════════════════════════════════════════════════════════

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

    // ═══════════════════════════════════════════════════════════════════════════
    // Listeners
    // ═══════════════════════════════════════════════════════════════════════════

    private void configurarListeners() {
        btnReintentar.setOnClickListener(v -> viewModel.cargarSucursales());
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Callback del Adapter → navegar a PedirTurnoActivity
    // ═══════════════════════════════════════════════════════════════════════════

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
