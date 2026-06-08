package com.damb.colacero.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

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

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapaActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 101;

    private MapView mapView;
    private ProgressBar progressBarMapa;
    private ImageButton btnVolver;
    private ColaCeroApiService api;

    // Estado de ubicación y datos
    private double clientLatitude = 0.0;
    private double clientLongitude = 0.0;
    private boolean hasLocation = false;
    private Marker clientMarker;
    private List<Sucursal> allSucursales;
    private android.location.LocationListener locationListener;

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
        requestLocationPermission();
        cargarSucursalesEnMapa();
    }

    private void configurarMapa() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setBuiltInZoomControls(true);
        mapView.setMultiTouchControls(true);

        IMapController mapController = mapView.getController();
        mapController.setZoom(13.0);
        
        // Centro de San Salvador como default (se actualizará con la ubicación del cliente o sucursales)
        GeoPoint startPoint = new GeoPoint(13.692940, -89.218191);
        mapController.setCenter(startPoint);
    }

    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            obtenerUbicacionActual();
        }
    }

    private void obtenerUbicacionActual() {
        try {
            LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            if (lm != null) {
                boolean gpsEnabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
                boolean networkEnabled = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
                
                Location loc = null;
                if (gpsEnabled) {
                    loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                }
                if (loc == null && networkEnabled) {
                    loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                }
                
                if (loc != null) {
                    clientLatitude = loc.getLatitude();
                    clientLongitude = loc.getLongitude();
                    hasLocation = true;
                    mostrarPosicionCliente();
                } else {
                    // Solicitar actualizaciones dinámicas si la última posición es nula
                    locationListener = new android.location.LocationListener() {
                        @Override
                        public void onLocationChanged(@NonNull Location location) {
                            clientLatitude = location.getLatitude();
                            clientLongitude = location.getLongitude();
                            hasLocation = true;
                            mostrarPosicionCliente();
                            removerActualizacionesUbicacion();
                        }
                        @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
                        @Override public void onProviderEnabled(@NonNull String provider) {}
                        @Override public void onProviderDisabled(@NonNull String provider) {}
                    };
                    if (gpsEnabled) {
                        lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
                    } else if (networkEnabled) {
                        lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, locationListener);
                    }
                }
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obtenerUbicacionActual();
            }
        }
    }

    private void mostrarPosicionCliente() {
        if (!hasLocation) return;
        
        if (clientMarker != null) {
            mapView.getOverlays().remove(clientMarker);
        }
        
        clientMarker = new Marker(mapView);
        clientMarker.setPosition(new GeoPoint(clientLatitude, clientLongitude));
        clientMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
        clientMarker.setTitle("Tu ubicación");
        clientMarker.setSnippet("Estás aquí");
        
        // Diferenciar la posición del cliente
        clientMarker.setIcon(getResources().getDrawable(org.osmdroid.library.R.drawable.marker_default));
        
        mapView.getOverlays().add(clientMarker);
        
        // Centrar mapa en la ubicación del cliente
        mapView.getController().animateTo(new GeoPoint(clientLatitude, clientLongitude));
        mapView.invalidate();
    }



    private void cargarSucursalesEnMapa() {
        progressBarMapa.setVisibility(View.VISIBLE);
        api.getSucursales().enqueue(new Callback<List<Sucursal>>() {
            @Override
            public void onResponse(Call<List<Sucursal>> call, Response<List<Sucursal>> response) {
                progressBarMapa.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    allSucursales = response.body();
                    String query = getIntent().getStringExtra("SEARCH_QUERY");
                    filtrarMarcadores(query != null ? query : "");
                    
                    // Si el cliente no tiene ubicación, centramos en el promedio de las sucursales
                    if (!hasLocation) {
                        centrarMapaEnPromedio(allSucursales);
                    }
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

    private void centrarMapaEnPromedio(List<Sucursal> sucursales) {
        if (sucursales == null || sucursales.isEmpty()) return;
        double sumLat = 0, sumLon = 0;
        int validCount = 0;
        for (Sucursal s : sucursales) {
            if (s.getLatitud() == 0 && s.getLongitud() == 0) continue;
            sumLat += s.getLatitud();
            sumLon += s.getLongitud();
            validCount++;
        }
        if (validCount > 0) {
            double avgLat = sumLat / validCount;
            double avgLon = sumLon / validCount;
            mapView.getController().animateTo(new GeoPoint(avgLat, avgLon));
            mapView.invalidate();
        }
    }

    private void filtrarMarcadores(String query) {
        mapView.getOverlays().clear();
        
        // Re-agregar marcador del cliente si existe
        if (hasLocation && clientMarker != null) {
            mapView.getOverlays().add(clientMarker);
        }
        
        if (allSucursales == null) return;
        
        String q = query.toLowerCase(Locale.ROOT).trim();
        for (Sucursal s : allSucursales) {
            if (s.getLatitud() == 0 && s.getLongitud() == 0) continue;
            
            boolean match = q.isEmpty() 
                || (s.getNombre() != null && s.getNombre().toLowerCase(Locale.ROOT).contains(q))
                || (s.getUbicacion() != null && s.getUbicacion().toLowerCase(Locale.ROOT).contains(q));
                
            if (match) {
                GeoPoint point = new GeoPoint(s.getLatitud(), s.getLongitud());
                Marker marker = new Marker(mapView);
                marker.setPosition(point);
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                marker.setTitle(s.getNombre());
                marker.setSnippet(s.getUbicacion());
                marker.setOnMarkerClickListener((m, map) -> {
                    mostrarBottomSheet(s);
                    return true;
                });
                mapView.getOverlays().add(marker);
            }
        }
        mapView.invalidate();
    }

    private String calcularEstadoSucursal(Sucursal s) {
        if ("cerrado".equalsIgnoreCase(s.getEstadoSucursal())) {
            return "Cerrado";
        }
        Calendar cal = Calendar.getInstance();
        int diaSemana = cal.get(Calendar.DAY_OF_WEEK);
        
        // Mapeamos DAY_OF_WEEK a abreviaturas en español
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

    private void mostrarBottomSheet(Sucursal sucursal) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_sucursal_mapa, null);

        TextView tvNombre      = view.findViewById(R.id.bs_tvNombreSucursal);
        TextView tvUbicacion   = view.findViewById(R.id.bs_tvUbicacion);
        TextView tvLogoInicial = view.findViewById(R.id.bs_tvLogoInicial);
        ImageView ivLogo       = view.findViewById(R.id.bs_ivLogo);
        TextView tvEstado      = view.findViewById(R.id.bs_tvEstado);
        TextView tvDistancia   = view.findViewById(R.id.bs_tvDistancia);
        Button btnPedirTurno   = view.findViewById(R.id.bs_btnPedirTurno);

        tvNombre.setText(sucursal.getNombre());
        tvUbicacion.setText(sucursal.getUbicacion());

        // Estado Abierto/Cerrado
        String estado = calcularEstadoSucursal(sucursal);
        tvEstado.setText(estado);
        if ("Cerrado".equalsIgnoreCase(estado)) {
            tvEstado.setBackgroundResource(R.drawable.bg_badge_cerrada);
        } else {
            tvEstado.setBackgroundResource(R.drawable.bg_badge_abierta);
        }

        // Distancia al cliente
        if (hasLocation) {
            float[] results = new float[1];
            Location.distanceBetween(clientLatitude, clientLongitude, sucursal.getLatitud(), sucursal.getLongitud(), results);
            float distKm = results[0] / 1000f;
            tvDistancia.setText(String.format(Locale.ROOT, "A %.1f km", distKm));
            tvDistancia.setVisibility(View.VISIBLE);
        } else {
            tvDistancia.setVisibility(View.GONE);
        }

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
            intent.putExtra("estado",         estado);
            intent.putExtra("telefono",       sucursal.getTelefono() != null ? sucursal.getTelefono() : "2246-0000");
            
            if (logoUrl != null) intent.putExtra("logo_url", logoUrl);
            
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
        removerActualizacionesUbicacion();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        removerActualizacionesUbicacion();
        if (mapView != null) {
            mapView.onDetach();
        }
    }

    private void removerActualizacionesUbicacion() {
        if (locationListener != null) {
            try {
                LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                if (lm != null) {
                    lm.removeUpdates(locationListener);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            locationListener = null;
        }
    }
}
