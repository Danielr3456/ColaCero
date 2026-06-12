package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.damb.colacero.R;
import com.damb.colacero.viewmodel.RegisterViewModel;

public class RegisterActivity extends AppCompatActivity {

    // ─── Views ────────────────────────────────────────────────────────────────
    private TextInputEditText etNombre;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmPassword;
    private Button            btnRegistrar;
    private ProgressBar       progressBar;
    private TextView          tvError;
    private TextView          tvIrALogin;

    // ─── ViewModel ────────────────────────────────────────────────────────────
    private RegisterViewModel viewModel;

    // ═══════════════════════════════════════════════════════════════════════════
    // Lifecycle
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        viewModel = new ViewModelProvider(this).get(RegisterViewModel.class);

        bindViews();
        observarViewModel();
        configurarListeners();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Inicialización
    // ═══════════════════════════════════════════════════════════════════════════

    private void bindViews() {
        etNombre          = findViewById(R.id.etNombre);
        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegistrar      = findViewById(R.id.btnRegistrar);
        progressBar       = findViewById(R.id.progressBar);
        tvError           = findViewById(R.id.tvError);
        tvIrALogin        = findViewById(R.id.tvIrALogin);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Observar ViewModel
    // ═══════════════════════════════════════════════════════════════════════════

    private void observarViewModel() {
        viewModel.registroResult.observe(this, resource -> {
            switch (resource.status) {

                case LOADING:
                    mostrarCargando(true);
                    tvError.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    // Registro exitoso → ir a EmailVerificationActivity
                    mostrarCargando(false);
                    irAEmailVerificationActivity();
                    break;

                case ERROR:
                    mostrarCargando(false);
                    tvError.setText(resource.message);
                    tvError.setVisibility(View.VISIBLE);
                    break;
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Listeners
    // ═══════════════════════════════════════════════════════════════════════════

    private void configurarListeners() {
        btnRegistrar.setOnClickListener(v -> intentarRegistro());

        // Volver al login sin crear un backstack nuevo
        tvIrALogin.setOnClickListener(v -> finish());
    }

    private void intentarRegistro() {
        String nombre    = obtenerTexto(etNombre);
        String email     = obtenerTexto(etEmail);
        String password  = obtenerTexto(etPassword);
        String confirm   = obtenerTexto(etConfirmPassword);

        // ─── Validaciones locales (antes de ir a Firebase) ────────────────────
        if (nombre.isEmpty()) {
            setError(etNombre, "Ingresa tu nombre completo.");
            return;
        }
        if (nombre.length() < 3) {
            setError(etNombre, "El nombre debe tener al menos 3 caracteres.");
            return;
        }
        if (email.isEmpty()) {
            setError(etEmail, "Ingresa tu correo electrónico.");
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            setError(etEmail, "El correo no tiene un formato válido.");
            return;
        }
        String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_\\-])(?=\\S+$).{8,}$";

        if (password.isEmpty()) {
            setError(etPassword, "Ingresa una contraseña.");
            return;
        }
        if (!password.matches(passwordRegex)) {
            setError(etPassword, "Mínimo 8 caracteres, 1 mayúscula, 1 minúscula, 1 número y 1 carácter especial.");
            return;
        }
        if (!password.equals(confirm)) {
            setError(etConfirmPassword, "Las contraseñas no coinciden.");
            return;
        }

        ocultarTeclado();
        viewModel.registrar(nombre, email, password);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Navegación
    // ═══════════════════════════════════════════════════════════════════════════

    private void irAEmailVerificationActivity() {
        Intent intent = new Intent(this, EmailVerificationActivity.class);
        // Limpia todo el backstack: Login → Register desaparecen
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Helpers UI
    // ═══════════════════════════════════════════════════════════════════════════

    private void mostrarCargando(boolean cargando) {
        btnRegistrar.setEnabled(!cargando);
        btnRegistrar.setText(cargando ? "" : "Crear cuenta");
        progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
    }

    private void setError(TextInputEditText campo, String mensaje) {
        campo.setError(mensaje);
        campo.requestFocus();
    }

    private String obtenerTexto(TextInputEditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }

    private void ocultarTeclado() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
