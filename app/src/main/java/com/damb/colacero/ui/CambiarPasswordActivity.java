package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.damb.colacero.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class CambiarPasswordActivity extends AppCompatActivity {

    // Declaración de variables de la vista
    private TextInputEditText etNuevaPassword;
    private TextInputEditText etConfirmarPassword;
    private MaterialButton btnGuardarPassword;
    private ProgressBar progressBarCambio;

    // Variable para guardar el usuario que viene del Login
    private String usuarioActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cambiar_password);

        // 1. Inicializar las vistas (Enlazamos Java con XML)
        etNuevaPassword = findViewById(R.id.etNuevaPassword);
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);
        btnGuardarPassword = findViewById(R.id.btnGuardarPassword);
        progressBarCambio = findViewById(R.id.progressBarCambio);

        // 2. Recibir el dato del Intent desde el LoginActivity
        if (getIntent() != null && getIntent().hasExtra("NOMBRE_USUARIO")) {
            usuarioActual = getIntent().getStringExtra("NOMBRE_USUARIO");
        }

        // 3. Configurar el evento del botón
        btnGuardarPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validarYGuardarPassword();
            }
        });
    }

    private void validarYGuardarPassword() {
        String nueva = etNuevaPassword.getText().toString().trim();
        String confirmar = etConfirmarPassword.getText().toString().trim();

        // Validaciones básicas de seguridad
        if (nueva.isEmpty() || confirmar.isEmpty()) {
            Toast.makeText(this, "Por favor, completa ambos campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nueva.length() < 6) {
            etNuevaPassword.setError("La contraseña debe tener al menos 6 caracteres");
            etNuevaPassword.requestFocus();
            return;
        }

        if (!nueva.equals(confirmar)) {
            etConfirmarPassword.setError("Las contraseñas no coinciden");
            etConfirmarPassword.requestFocus();
            return;
        }

        // Si todo está correcto, procedemos a actualizar
        actualizarPasswordEnServidor(nueva);
    }

    private void actualizarPasswordEnServidor(String nuevaPassword) {
        btnGuardarPassword.setEnabled(false);
        btnGuardarPassword.setText("");
        progressBarCambio.setVisibility(View.VISIBLE);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            user.updatePassword(nuevaPassword)
                    .addOnCompleteListener(task -> {
                        btnGuardarPassword.setEnabled(true);
                        btnGuardarPassword.setText("Guardar y Continuar");
                        progressBarCambio.setVisibility(View.GONE);

                        if (task.isSuccessful()) {
                            Toast.makeText(CambiarPasswordActivity.this, "¡Contraseña actualizada con éxito!", Toast.LENGTH_SHORT).show();
                            irAlPanelEmpleado();
                        } else {
                            Toast.makeText(CambiarPasswordActivity.this, "Error al actualizar: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            Toast.makeText(this, "No hay sesión activa en Firebase", Toast.LENGTH_SHORT).show();
        }
    }

    private void irAlPanelEmpleado() {
        // Redirigir a la pantalla principal del empleado
        Intent intent = new Intent(CambiarPasswordActivity.this, EmpleadoDashboardActivity.class);

        // Limpiamos el historial para que no pueda volver a esta pantalla con el botón "Atrás"
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}