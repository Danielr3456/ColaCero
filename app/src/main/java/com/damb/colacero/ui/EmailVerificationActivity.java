package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.damb.colacero.R;
import com.damb.colacero.util.SessionManager;

public class EmailVerificationActivity extends AppCompatActivity {

    private TextView       tvUserEmail;
    private MaterialButton btnYaVerifique;
    private MaterialButton btnReenviarCorreo;
    private TextView       tvCerrarSesion;
    private ProgressBar    progressBar;

    private FirebaseAuth mAuth;
    private CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_verification);

        mAuth = FirebaseAuth.getInstance();
        bindViews();
        configurarUI();
        configurarListeners();
    }

    private void bindViews() {
        tvUserEmail       = findViewById(R.id.tvUserEmail);
        btnYaVerifique    = findViewById(R.id.btnYaVerifique);
        btnReenviarCorreo = findViewById(R.id.btnReenviarCorreo);
        tvCerrarSesion    = findViewById(R.id.tvCerrarSesion);
        progressBar       = findViewById(R.id.progressBar);
    }

    private void configurarUI() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            tvUserEmail.setText(user.getEmail());
        } else {
            // Si no hay usuario, volver a Login
            irALogin();
        }
    }

    private void configurarListeners() {
        btnYaVerifique.setOnClickListener(v -> verificarEstadoCorreo());
        btnReenviarCorreo.setOnClickListener(v -> reenviarCorreoConfirmacion());
        tvCerrarSesion.setOnClickListener(v -> cerrarSesionYSalir());
    }

    private void verificarEstadoCorreo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            irALogin();
            return;
        }

        mostrarCargando(true);

        // Recargar el estado del usuario desde Firebase para actualizar isEmailVerified()
        user.reload().addOnCompleteListener(task -> {
            mostrarCargando(false);
            if (task.isSuccessful()) {
                FirebaseUser refreshedUser = mAuth.getCurrentUser();
                if (refreshedUser != null && refreshedUser.isEmailVerified()) {
                    Toast.makeText(this, "¡Correo verificado con éxito!", Toast.LENGTH_SHORT).show();
                    
                    // Guardar datos en caché local para el cliente
                    guardarDatosLocales(refreshedUser);
                    
                    // Redirigir a MainActivity
                    irAMainActivity();
                } else {
                    Toast.makeText(this, "El correo electrónico aún no ha sido verificado. Revisa tu bandeja de entrada.", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "Error al actualizar el estado: " + (task.getException() != null ? task.getException().getMessage() : "Desconocido"), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void reenviarCorreoConfirmacion() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            irALogin();
            return;
        }

        if (isTimerRunning) return;

        btnReenviarCorreo.setEnabled(false);

        user.sendEmailVerification().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Correo de confirmación enviado.", Toast.LENGTH_SHORT).show();
                iniciarTimerReenvio();
            } else {
                btnReenviarCorreo.setEnabled(true);
                Toast.makeText(this, "Error al enviar correo: " + (task.getException() != null ? task.getException().getMessage() : "Desconocido"), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void iniciarTimerReenvio() {
        isTimerRunning = true;
        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                btnReenviarCorreo.setText("Reenviar en (" + (millisUntilFinished / 1000) + "s)");
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                btnReenviarCorreo.setEnabled(true);
                btnReenviarCorreo.setText("Reenviar correo de confirmación");
            }
        }.start();
    }

    private void cerrarSesionYSalir() {
        // Detener el timer si está corriendo
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        
        // Limpiar sesión local
        new SessionManager(this).clear();
        mAuth.signOut();
        
        irALogin();
    }

    private void guardarDatosLocales(FirebaseUser user) {
        android.content.SharedPreferences.Editor editor = getSharedPreferences("ColaCeroPrefs", MODE_PRIVATE).edit();
        editor.putString("user_rol", "cliente");
        editor.putString("user_nombre", user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : "Usuario");
        editor.apply();

        SessionManager sessionManager = new SessionManager(this);
        sessionManager.setUid(user.getUid());
        sessionManager.setRol("cliente");
    }

    private void irAMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void mostrarCargando(boolean cargando) {
        btnYaVerifique.setEnabled(!cargando);
        btnYaVerifique.setText(cargando ? "" : "Ya verifiqué mi correo");
        progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
