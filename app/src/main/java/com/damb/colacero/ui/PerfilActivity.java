package com.damb.colacero.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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
import com.damb.colacero.network.dto.ActualizarPerfilRequest;
import com.damb.colacero.network.dto.UsuarioResponse;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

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

public class PerfilActivity extends AppCompatActivity {

    // ─── Constantes Cloudinary ────────────────────────────────────────────────
    private static final String CLOUDINARY_CLOUD = "di6vgn2zv";
    private static final String CLOUDINARY_PRESET = "uqujqufj";
    private static final String CLOUDINARY_UPLOAD_URL =
            "https://api.cloudinary.com/v1_1/" + CLOUDINARY_CLOUD + "/image/upload";

    // ─── Estado ───────────────────────────────────────────────────────────────
    private String firebaseUid;
    private String fotoUrlActual = null;
    private String emailActual = "";

    // ─── Views ────────────────────────────────────────────────────────────────
    private ImageView ivFotoPerfil;
    private TextView tvFotoIniciales;
    private ProgressBar progressFoto;
    private EditText etNombre;
    private TextView tvEmail;
    private RadioGroup rgLimiteNotificacion;
    private RadioButton rbTresTurnos;
    private RadioButton rbCincoTurnos;
    private MaterialButton btnGuardar;
    private ProgressBar progressGuardar;

    // ─── Selector de imagen ───────────────────────────────────────────────────
    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.PickVisualMedia(),
                    uri -> {
                        if (uri != null) subirImagenACloudinary(uri);
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Sesión no válida", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        firebaseUid = user.getUid();
        emailActual = user.getEmail();

        bindViews();
        configurarListeners();
        cargarDatosUsuario();
    }

    private void bindViews() {
        ivFotoPerfil = findViewById(R.id.ivFotoPerfil);
        tvFotoIniciales = findViewById(R.id.tvFotoIniciales);
        progressFoto = findViewById(R.id.progressFoto);
        etNombre = findViewById(R.id.etNombre);
        tvEmail = findViewById(R.id.tvEmail);
        rgLimiteNotificacion = findViewById(R.id.rgLimiteNotificacion);
        rbTresTurnos = findViewById(R.id.rbTresTurnos);
        rbCincoTurnos = findViewById(R.id.rbCincoTurnos);
        btnGuardar = findViewById(R.id.btnGuardar);
        progressGuardar = findViewById(R.id.progressGuardar);

        tvEmail.setText(emailActual);
    }

    private void configurarListeners() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        MaterialButton btnCambiarFoto = findViewById(R.id.btnCambiarFoto);
        btnCambiarFoto.setOnClickListener(v ->
                imagePicker.launch(
                        new PickVisualMediaRequest.Builder()
                                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                .build()
                )
        );

        btnGuardar.setOnClickListener(v -> guardarCambios());
    }

    private void cargarDatosUsuario() {
        ColaCeroApiService api = RetrofitClient.getInstance().getApiService();
        api.getUsuarioPorUid(firebaseUid).enqueue(new retrofit2.Callback<UsuarioResponse>() {
            @Override
            public void onResponse(retrofit2.Call<UsuarioResponse> call, retrofit2.Response<UsuarioResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UsuarioResponse u = response.body();
                    runOnUiThread(() -> {
                        etNombre.setText(u.getNombre());
                        if (u.getNombre() != null && !u.getNombre().isEmpty()) {
                            tvFotoIniciales.setText(String.valueOf(u.getNombre().charAt(0)).toUpperCase(Locale.ROOT));
                        }

                        fotoUrlActual = u.getFotoUrl();
                        if (fotoUrlActual != null && !fotoUrlActual.isEmpty()) {
                            mostrarFoto(fotoUrlActual);
                        }

                        if (u.getLimiteNotificacion() == 5) {
                            rbCincoTurnos.setChecked(true);
                        } else {
                            rbTresTurnos.setChecked(true);
                        }
                    });
                }
            }

            @Override
            public void onFailure(retrofit2.Call<UsuarioResponse> call, Throwable t) {
                runOnUiThread(() ->
                        Toast.makeText(PerfilActivity.this, "Error al cargar perfil", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void subirImagenACloudinary(Uri imageUri) {
        progressFoto.setVisibility(View.VISIBLE);

        new Thread(() -> {
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                if (inputStream == null) {
                    runOnUiThread(() -> progressFoto.setVisibility(View.GONE));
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
                        .addFormDataPart("file", "perfil.jpg",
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
                            progressFoto.setVisibility(View.GONE);
                            Toast.makeText(PerfilActivity.this,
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
                                fotoUrlActual = url;
                                runOnUiThread(() -> {
                                    progressFoto.setVisibility(View.GONE);
                                    mostrarFoto(url);
                                    Toast.makeText(PerfilActivity.this,
                                            "Foto cargada ✓", Toast.LENGTH_SHORT).show();
                                });
                            } else {
                                runOnUiThread(() -> {
                                    progressFoto.setVisibility(View.GONE);
                                    Toast.makeText(PerfilActivity.this,
                                            "Error al procesar subida", Toast.LENGTH_LONG).show();
                                });
                            }
                        } catch (Exception e) {
                            runOnUiThread(() -> progressFoto.setVisibility(View.GONE));
                        }
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressFoto.setVisibility(View.GONE);
                    Toast.makeText(this, "Error al leer imagen", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void mostrarFoto(String url) {
        ivFotoPerfil.setVisibility(View.VISIBLE);
        tvFotoIniciales.setVisibility(View.GONE);
        Glide.with(this)
                .load(url)
                .transform(new CircleCrop())
                .placeholder(R.drawable.bg_logo_circle)
                .into(ivFotoPerfil);
    }

    private void guardarCambios() {
        String nombre = etNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        btnGuardar.setEnabled(false);
        progressGuardar.setVisibility(View.VISIBLE);

        int limite = rbCincoTurnos.isChecked() ? 5 : 3;

        ActualizarPerfilRequest request = new ActualizarPerfilRequest(nombre, fotoUrlActual, limite);

        ColaCeroApiService api = RetrofitClient.getInstance().getApiService();
        api.actualizarPerfil(firebaseUid, request).enqueue(new retrofit2.Callback<UsuarioResponse>() {
            @Override
            public void onResponse(retrofit2.Call<UsuarioResponse> call, retrofit2.Response<UsuarioResponse> response) {
                progressGuardar.setVisibility(View.GONE);
                btnGuardar.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(PerfilActivity.this, "¡Perfil actualizado con éxito!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    String errorMsg = "Error al guardar perfil";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += ": " + response.errorBody().string();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(PerfilActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<UsuarioResponse> call, Throwable t) {
                progressGuardar.setVisibility(View.GONE);
                btnGuardar.setEnabled(true);
                Toast.makeText(PerfilActivity.this, "Sin conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
