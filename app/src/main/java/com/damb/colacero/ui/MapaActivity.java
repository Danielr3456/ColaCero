package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.damb.colacero.R;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.Sucursal;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapaActivity extends AppCompatActivity {

    private MapView mapView;
    private ProgressBar progressBarMapa;
    private ImageButton btnVolver;
    private ColaCeroApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Importante configurar osmdroid antes de setear el layout
        Configuration.getInstance().load(getApplicationContext(), PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));

        setContentView(R.layout.activity_mapa);

        mapView = findViewById(R.id.mapView);
        progressBarMapa = findViewById(R.id.progressBarMapa);
        btnVolver = findViewById(R.id.btnVolver);
        
        api = RetrofitClient.getInstance().getApiService();

        btnVolver.setOnClickListener(v -> finish());

        configurarMapa();
        cargarSucursalesEnMapa();
    }

    private void configurarMapa() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setBuiltInZoomControls(true);
        mapView.setMultiTouchControls(true);

        IMapController mapController = mapView.getController();
        mapController.setZoom(13.0);
        
        // Centro de San Salvador como default (se actualizará cuando carguen las sucursales)
        GeoPoint startPoint = new GeoPoint(13.692940, -89.218191);
        mapController.setCenter(startPoint);
    }

    private void cargarSucursalesEnMapa() {
        progressBarMapa.setVisibility(View.VISIBLE);
        api.getSucursales().enqueue(new Callback<List<Sucursal>>() {
            @Override
            public void onResponse(Call<List<Sucursal>> call, Response<List<Sucursal>> response) {
                progressBarMapa.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Sucursal> sucursales = response.body();
                    mostrarMarcadores(sucursales);
                } else {
                    Toast.makeText(MapaActivity.this, "Error al cargar sucursales", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Sucursal>> call, Throwable t) {
                progressBarMapa.setVisibility(View.GONE);
                Toast.makeText(MapaActivity.this, "Error de red al cargar el mapa", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarMarcadores(List<Sucursal> sucursales) {
        if (sucursales.isEmpty()) return;

        double sumLat = 0, sumLon = 0;
        int validCount = 0;

        for (Sucursal s : sucursales) {
            if (s.getLatitud() == 0 && s.getLongitud() == 0) continue; // Skip invalid coordinates

            GeoPoint point = new GeoPoint(s.getLatitud(), s.getLongitud());
            Marker marker = new Marker(mapView);
            marker.setPosition(point);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(s.getNombre());
            marker.setSnippet(s.getUbicacion());
            
            // Evento al hacer tap en el marcador
            marker.setOnMarkerClickListener((m, map) -> {
                mostrarBottomSheet(s);
                return true;
            });

            mapView.getOverlays().add(marker);

            sumLat += s.getLatitud();
            sumLon += s.getLongitud();
            validCount++;
        }

        if (validCount > 0) {
            // Centrar mapa en el promedio de coordenadas
            double avgLat = sumLat / validCount;
            double avgLon = sumLon / validCount;
            mapView.getController().animateTo(new GeoPoint(avgLat, avgLon));
            mapView.invalidate(); // Refrescar mapa
        }
    }

    private void mostrarBottomSheet(Sucursal sucursal) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_sucursal_mapa, null);

        TextView tvNombre      = view.findViewById(R.id.bs_tvNombreSucursal);
        TextView tvUbicacion   = view.findViewById(R.id.bs_tvUbicacion);
        TextView tvLogoInicial = view.findViewById(R.id.bs_tvLogoInicial);
        ImageView ivLogo       = view.findViewById(R.id.bs_ivLogo);
        Button btnPedirTurno   = view.findViewById(R.id.bs_btnPedirTurno);

        tvNombre.setText(sucursal.getNombre());
        tvUbicacion.setText(sucursal.getUbicacion());

        // Inicial del nombre como placeholder
        if (sucursal.getNombre() != null && !sucursal.getNombre().isEmpty()) {
            tvLogoInicial.setText(
                String.valueOf(sucursal.getNombre().charAt(0)).toUpperCase(Locale.ROOT));
        }

        // Logo desde Cloudinary
        String logoUrl = sucursal.getLogoUrl();
        if (logoUrl != null && !logoUrl.isEmpty()) {
            ivLogo.setVisibility(View.VISIBLE);
            tvLogoInicial.setVisibility(View.GONE);
            Glide.with(this)
                    .load(logoUrl)
                    .transform(new CircleCrop())
                    .placeholder(R.drawable.bg_logo_circle)
                    .into(ivLogo);
        }

        btnPedirTurno.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            Intent intent = new Intent(this, PedirTurnoActivity.class);
            intent.putExtra("id_sucursal",    sucursal.getId());
            intent.putExtra("nombre_sucursal",sucursal.getNombre());
            intent.putExtra("direccion",      sucursal.getUbicacion() != null ? sucursal.getUbicacion() : "");
            intent.putExtra("estado",         "Abierta");
            // Pasar logo_url para que PedirTurnoActivity lo muestre en el header
            if (logoUrl != null) intent.putExtra("logo_url", logoUrl);
            // Pasar horario formateado si está disponible
            if (sucursal.getHoraApertura() != null && sucursal.getHoraCierre() != null) {
                String dias = sucursal.getDiasAtencion() != null ? sucursal.getDiasAtencion() : "Lun-Vie";
                intent.putExtra("horario",
                    dias + " " + sucursal.getHoraApertura() + "-" + sucursal.getHoraCierre());
            }
            startActivity(intent);
        });

        bottomSheetDialog.setContentView(view);
        bottomSheetDialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume(); 
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();  
    }
}
