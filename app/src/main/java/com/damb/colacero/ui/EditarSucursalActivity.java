package com.damb.colacero.ui;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.damb.colacero.R;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.EditarSucursalRequest;
import com.damb.colacero.network.dto.Sucursal;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


/**
 * EditarSucursalActivity — permite al admin actualizar el horario, días y logo de su sucursal.
 *
 * Flujo del logo:
 *   Admin elige imagen → OkHttp sube a Cloudinary → se obtiene secure_url
 *   → se muestra en preview → al guardar, se envía al backend con PUT /api/sucursales/:id
 */
public class EditarSucursalActivity extends AppCompatActivity {

    // ─── Constantes Cloudinary ────────────────────────────────────────────────
    private static final String CLOUDINARY_CLOUD = "di6vgn2zv";
    private static final String CLOUDINARY_PRESET = "uqujqufj";
    private static final String CLOUDINARY_UPLOAD_URL =
            "https://api.cloudinary.com/v1_1/" + CLOUDINARY_CLOUD + "/image/upload";

    // ─── Estado ───────────────────────────────────────────────────────────────
    private int    idSucursal;
    private String logoUrlActual = null;   // URL guardada en la BD (o nueva tras subir)
    private String horaAperturaActual = "08:00";
    private String horaCierreActual   = "17:00";

    // ─── Views ────────────────────────────────────────────────────────────────
    private ImageView    ivLogoSucursal;
    private TextView     tvLogoIniciales;
    private ProgressBar  progressLogo;
    private TextView     tvHoraApertura;
    private TextView     tvHoraCierre;
    private ChipGroup    chipGroupDias;
    private MaterialButton btnGuardar;
    private ProgressBar  progressGuardar;
    private android.widget.EditText etTelefono;
    private androidx.appcompat.widget.SwitchCompat switchEstadoManual;

    // Chips de días
    private Chip chipLun, chipMar, chipMie, chipJue, chipVie, chipSab, chipDom;

    // ─── Selector de imagen ───────────────────────────────────────────────────
    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.PickVisualMedia(),
                    uri -> {
                        if (uri != null) subirImagenACloudinary(uri);
                    }
            );

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_sucursal);

        idSucursal = getIntent().getIntExtra("id_sucursal", -1);

        bindViews();
        configurarListeners();
        cargarDatosSucursal();
    }

    // ─── Inicialización ───────────────────────────────────────────────────────

    private void bindViews() {
        ivLogoSucursal  = findViewById(R.id.ivLogoSucursal);
        tvLogoIniciales = findViewById(R.id.tvLogoIniciales);
        progressLogo    = findViewById(R.id.progressLogo);
        tvHoraApertura  = findViewById(R.id.tvHoraApertura);
        tvHoraCierre    = findViewById(R.id.tvHoraCierre);
        chipGroupDias   = findViewById(R.id.chipGroupDias);
        btnGuardar      = findViewById(R.id.btnGuardar);
        progressGuardar = findViewById(R.id.progressGuardar);
        etTelefono      = findViewById(R.id.etTelefono);
        switchEstadoManual = findViewById(R.id.switchEstadoManual);

        chipLun = findViewById(R.id.chipLun);
        chipMar = findViewById(R.id.chipMar);
        chipMie = findViewById(R.id.chipMie);
        chipJue = findViewById(R.id.chipJue);
        chipVie = findViewById(R.id.chipVie);
        chipSab = findViewById(R.id.chipSab);
        chipDom = findViewById(R.id.chipDom);
    }

    private void configurarListeners() {
        // Botón volver
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Cambiar logo
        MaterialButton btnCambiarLogo = findViewById(R.id.btnCambiarLogo);
        btnCambiarLogo.setOnClickListener(v ->
            imagePicker.launch(
                new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build()
            )
        );

        // Time pickers
        tvHoraApertura.setOnClickListener(v -> mostrarTimePicker(true));
        tvHoraCierre.setOnClickListener(v -> mostrarTimePicker(false));

        // Switch Estado
        switchEstadoManual.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                switchEstadoManual.setText("Estado: Abierta (Horario automático)");
            } else {
                switchEstadoManual.setText("Estado: Cerrada manualmente");
            }
        });

        // Guardar
        btnGuardar.setOnClickListener(v -> guardarCambios());
    }

    // ─── Carga de datos actuales ──────────────────────────────────────────────

    private void cargarDatosSucursal() {
        if (idSucursal < 0) return;

        ColaCeroApiService api = RetrofitClient.getInstance().getApiService();
        api.getSucursalPorId(idSucursal).enqueue(new retrofit2.Callback<Sucursal>() {
            @Override
            public void onResponse(retrofit2.Call<Sucursal> call,
                                   retrofit2.Response<Sucursal> response) {
                if (!response.isSuccessful() || response.body() == null) return;
                Sucursal s = response.body();
                runOnUiThread(() -> precargarFormulario(s));
            }

            @Override
            public void onFailure(retrofit2.Call<Sucursal> call, Throwable t) {
                runOnUiThread(() ->
                    Toast.makeText(EditarSucursalActivity.this,
                        "Error al cargar datos", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void precargarFormulario(Sucursal s) {
        // Iniciales para el logo placeholder
        if (s.getNombre() != null && !s.getNombre().isEmpty()) {
            tvLogoIniciales.setText(String.valueOf(s.getNombre().charAt(0)).toUpperCase(Locale.ROOT));
        }

        // Logo desde Cloudinary
        logoUrlActual = s.getLogoUrl();
        if (logoUrlActual != null && !logoUrlActual.isEmpty()) {
            mostrarLogo(logoUrlActual);
        }

        // Horario
        if (s.getHoraApertura() != null) {
            horaAperturaActual = s.getHoraApertura();
            tvHoraApertura.setText(horaAperturaActual);
        }
        if (s.getHoraCierre() != null) {
            horaCierreActual = s.getHoraCierre();
            tvHoraCierre.setText(horaCierreActual);
        }

        // Días
        String dias = s.getDiasAtencion() != null ? s.getDiasAtencion() : "";
        chipLun.setChecked(dias.contains("Lun"));
        chipMar.setChecked(dias.contains("Mar"));
        chipMie.setChecked(dias.contains("Mié") || dias.contains("Mie"));
        chipJue.setChecked(dias.contains("Jue"));
        chipVie.setChecked(dias.contains("Vie"));
        chipSab.setChecked(dias.contains("Sáb") || dias.contains("Sab"));
        chipDom.setChecked(dias.contains("Dom"));

        if (s.getTelefono() != null) {
            etTelefono.setText(s.getTelefono());
        }

        // Estado
        if ("cerrado".equalsIgnoreCase(s.getEstadoSucursal())) {
            switchEstadoManual.setChecked(false);
            switchEstadoManual.setText("Estado: Cerrada manualmente");
        } else {
            switchEstadoManual.setChecked(true);
            switchEstadoManual.setText("Estado: Abierta (Horario automático)");
        }
    }

    // ─── TimePicker ───────────────────────────────────────────────────────────

    private void mostrarTimePicker(boolean esApertura) {
        String horaActual = esApertura ? horaAperturaActual : horaCierreActual;
        int hora = 8, minuto = 0;
        try {
            String[] partes = horaActual.split(":");
            hora   = Integer.parseInt(partes[0]);
            minuto = Integer.parseInt(partes[1]);
        } catch (Exception ignored) {}

        new TimePickerDialog(this, (view, h, m) -> {
            String formatted = String.format(Locale.ROOT, "%02d:%02d", h, m);
            if (esApertura) {
                horaAperturaActual = formatted;
                tvHoraApertura.setText(formatted);
            } else {
                horaCierreActual = formatted;
                tvHoraCierre.setText(formatted);
            }
        }, hora, minuto, true).show();
    }

    // ─── Subida de imagen a Cloudinary ────────────────────────────────────────

    private void subirImagenACloudinary(Uri imageUri) {
        progressLogo.setVisibility(View.VISIBLE);

        new Thread(() -> {
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                if (inputStream == null) {
                    runOnUiThread(() -> progressLogo.setVisibility(View.GONE));
                    return;
                }
                java.io.ByteArrayOutputStream byteBuffer = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    byteBuffer.write(buffer, 0, len);
                }
                byte[] imageBytes = byteBuffer.toByteArray();
                inputStream.close();

                OkHttpClient client = new OkHttpClient();

                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("upload_preset", CLOUDINARY_PRESET)
                        .addFormDataPart("file", "logo.jpg",
                                RequestBody.create(imageBytes, MediaType.parse("image/*")))
                        .build();

                Request request = new Request.Builder()
                        .url(CLOUDINARY_UPLOAD_URL)
                        .post(requestBody)
                        .build();

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        runOnUiThread(() -> {
                            progressLogo.setVisibility(View.GONE);
                            Toast.makeText(EditarSucursalActivity.this,
                                    "Error al subir imagen", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        String body = response.body() != null ? response.body().string() : "";
                        try {
                            JSONObject json = new JSONObject(body);
                            String url = json.optString("secure_url", null);
                            if (url != null && !url.isEmpty()) {
                                logoUrlActual = url;
                                runOnUiThread(() -> {
                                    progressLogo.setVisibility(View.GONE);
                                    mostrarLogo(url);
                                    Toast.makeText(EditarSucursalActivity.this,
                                            "Logo cargado ✓", Toast.LENGTH_SHORT).show();
                                });
                            } else {
                                runOnUiThread(() -> {
                                    progressLogo.setVisibility(View.GONE);
                                    Toast.makeText(EditarSucursalActivity.this,
                                            "Error: respuesta inesperada de Cloudinary",
                                            Toast.LENGTH_LONG).show();
                                });
                            }
                        } catch (Exception e) {
                            runOnUiThread(() -> progressLogo.setVisibility(View.GONE));
                        }
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressLogo.setVisibility(View.GONE);
                    Toast.makeText(this, "Error al leer imagen", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    /** Carga la URL del logo con Glide y oculta las iniciales */
    private void mostrarLogo(String url) {
        ivLogoSucursal.setVisibility(View.VISIBLE);
        tvLogoIniciales.setVisibility(View.GONE);
        Glide.with(this)
                .load(url)
                .transform(new CircleCrop())
                .placeholder(R.drawable.bg_logo_circle)
                .into(ivLogoSucursal);
    }

    // ─── Guardar en backend ───────────────────────────────────────────────────

    private void guardarCambios() {
        btnGuardar.setEnabled(false);
        progressGuardar.setVisibility(View.VISIBLE);

        // Construir CSV de días seleccionados
        StringBuilder dias = new StringBuilder();
        if (chipLun.isChecked()) append(dias, "Lun");
        if (chipMar.isChecked()) append(dias, "Mar");
        if (chipMie.isChecked()) append(dias, "Mié");
        if (chipJue.isChecked()) append(dias, "Jue");
        if (chipVie.isChecked()) append(dias, "Vie");
        if (chipSab.isChecked()) append(dias, "Sáb");
        if (chipDom.isChecked()) append(dias, "Dom");

        String telefonoVal = etTelefono.getText().toString().trim();
        String estadoSucursalVal = switchEstadoManual.isChecked() ? "automatico" : "cerrado";

        EditarSucursalRequest body = new EditarSucursalRequest(
                horaAperturaActual,
                horaCierreActual,
                dias.toString(),
                logoUrlActual,
                telefonoVal,
                estadoSucursalVal
        );

        ColaCeroApiService api = RetrofitClient.getInstance().getApiService();
        api.actualizarSucursal(idSucursal, body).enqueue(new retrofit2.Callback<Sucursal>() {
            @Override
            public void onResponse(retrofit2.Call<Sucursal> call,
                                   retrofit2.Response<Sucursal> response) {
                progressGuardar.setVisibility(View.GONE);
                btnGuardar.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(EditarSucursalActivity.this,
                            "¡Cambios guardados!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditarSucursalActivity.this,
                            "Error al guardar (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<Sucursal> call, Throwable t) {
                progressGuardar.setVisibility(View.GONE);
                btnGuardar.setEnabled(true);
                Toast.makeText(EditarSucursalActivity.this,
                        "Sin conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void append(StringBuilder sb, String valor) {
        if (sb.length() > 0) sb.append(",");
        sb.append(valor);
    }
}
