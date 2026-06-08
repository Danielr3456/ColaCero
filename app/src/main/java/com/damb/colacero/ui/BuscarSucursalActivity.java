package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.Sucursal;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuscarSucursalActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private EditText etBuscar;
    private ImageButton btnClear;
    private RecyclerView rvResultados;
    private LinearLayout layoutNoResults;
    private View btnVerEnMapa;

    private ColaCeroApiService api;
    private SucursalAdapter adapter;
    private List<Sucursal> todasLasSucursales = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscar_sucursal);

        api = RetrofitClient.getInstance().getApiService();

        bindViews();
        setupRecyclerView();
        setupListeners();
        cargarSucursales();
    }

    private void bindViews() {
        btnBack = findViewById(R.id.btnBack);
        etBuscar = findViewById(R.id.etBuscar);
        btnClear = findViewById(R.id.btnClear);
        rvResultados = findViewById(R.id.rvResultados);
        layoutNoResults = findViewById(R.id.layoutNoResults);
        btnVerEnMapa = findViewById(R.id.btnVerEnMapa);
    }

    private void setupRecyclerView() {
        rvResultados.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new SucursalAdapter(sucursal -> {
            // Ir a PedirTurnoActivity para solicitar el turno
            Intent intent = new Intent(BuscarSucursalActivity.this, PedirTurnoActivity.class);
            intent.putExtra("id_sucursal", sucursal.getId());
            intent.putExtra("nombre_sucursal", sucursal.getNombre());
            intent.putExtra("direccion", sucursal.getUbicacion() != null ? sucursal.getUbicacion() : "");
            intent.putExtra("telefono", sucursal.getTelefono() != null ? sucursal.getTelefono() : "2246-0000");
            
            String estado = calcularEstadoSucursal(sucursal);
            intent.putExtra("estado", estado);
            
            if (sucursal.getLogoUrl() != null) {
                intent.putExtra("logo_url", sucursal.getLogoUrl());
            }
            
            if (sucursal.getHoraApertura() != null && sucursal.getHoraCierre() != null) {
                String dias = sucursal.getDiasAtencion() != null ? sucursal.getDiasAtencion() : "Lun-Vie";
                intent.putExtra("horario", dias + " " + sucursal.getHoraApertura() + "-" + sucursal.getHoraCierre());
            }
            startActivity(intent);
        });
        rvResultados.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnClear.setOnClickListener(v -> etBuscar.setText(""));

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String texto = s.toString();
                btnClear.setVisibility(texto.isEmpty() ? View.GONE : View.VISIBLE);
                filtrarResultados(texto);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnVerEnMapa.setOnClickListener(v -> {
            String query = etBuscar.getText().toString().trim();
            Intent intent = new Intent(BuscarSucursalActivity.this, MapaActivity.class);
            intent.putExtra("SEARCH_QUERY", query);
            startActivity(intent);
        });
    }

    private void cargarSucursales() {
        api.getSucursales().enqueue(new Callback<List<Sucursal>>() {
            @Override
            public void onResponse(Call<List<Sucursal>> call, Response<List<Sucursal>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    todasLasSucursales = response.body();
                    adapter.setSucursales(todasLasSucursales);
                    
                    // Si ya venía una búsqueda desde el inicio, la procesamos
                    String queryInicial = getIntent().getStringExtra("SEARCH_QUERY");
                    if (queryInicial != null && !queryInicial.isEmpty()) {
                        etBuscar.setText(queryInicial);
                        etBuscar.setSelection(queryInicial.length());
                    }
                } else {
                    Toast.makeText(BuscarSucursalActivity.this, "Error al cargar sucursales", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Sucursal>> call, Throwable t) {
                Toast.makeText(BuscarSucursalActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrarResultados(String texto) {
        adapter.filtrar(texto);
        
        // Mostrar / Ocultar el estado vacío
        boolean vacio = adapter.getItemCount() == 0;
        layoutNoResults.setVisibility(vacio ? View.VISIBLE : View.GONE);
        rvResultados.setVisibility(vacio ? View.GONE : View.VISIBLE);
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
}
