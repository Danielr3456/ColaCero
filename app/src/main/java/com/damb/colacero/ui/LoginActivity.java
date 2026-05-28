package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.damb.colacero.R;
import com.damb.colacero.network.dto.UsuarioResponse;
import com.damb.colacero.util.Resource;
import com.damb.colacero.util.SessionManager;
import com.damb.colacero.viewmodel.AuthViewModel;
import com.google.firebase.auth.FirebaseAuth;

/**
 * LoginActivity — solo gestiona la UI.
 *
 * Responsabilidades:
 *  - Recoger email y contraseña
 *  - Disparar login a través del ViewModel
 *  - Observar el LiveData y reaccionar al estado (loading/success/error)
 *  - Navegar a MainActivity cuando el login es exitoso
 */
public class LoginActivity extends AppCompatActivity {

    // ─── Views ────────────────────────────────────────────────────────────────
    private TextInputEditText etEmail;      // ID en XML: etDocumento
    private TextInputEditText etPassword;
    private Button            btnLogin;
    private ProgressBar       progressBar;
    private TextView          tvRegister;

    // ─── ViewModel ────────────────────────────────────────────────────────────
    private AuthViewModel viewModel;

    // ═══════════════════════════════════════════════════════════════════════════
    // Lifecycle
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Si ya hay sesión activa, saltar al dashboard correspondiente
        SessionManager session = new SessionManager(this);
        if (viewModel.haySessionActiva() && session.getUid() != null) {
            String rol = session.getRol();
            if ("admin".equalsIgnoreCase(rol) || "admin_sucursal".equalsIgnoreCase(rol)) {
                Intent intent = new Intent(this, AdminDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intent.putExtra("id_sucursal", session.getSucursalId());
                if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                    intent.putExtra("nombre_sucursal", FirebaseAuth.getInstance().getCurrentUser().getDisplayName());
                }
                startActivity(intent);
                finish();
            } else {
                irAMainActivity();
            }
            return;
        }

        setContentView(R.layout.login);
        bindViews();
        observarViewModel();
        configurarListeners();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Inicialización
    // ═══════════════════════════════════════════════════════════════════════════

    private void bindViews() {
        etEmail     = findViewById(R.id.etDocumento); // ID del campo email en el XML
        etPassword  = findViewById(R.id.etPassword);
        btnLogin    = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        tvRegister  = findViewById(R.id.tvRegister);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Observar ViewModel
    // ═══════════════════════════════════════════════════════════════════════════

    private void observarViewModel() {
        viewModel.loginResult.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    mostrarCargando(true);
                    break;
                case SUCCESS:
                    mostrarCargando(false);
                    // Redirige segun el rol devuelto por la API
                    UsuarioResponse usuario = resource.data;
                    if (usuario != null) {
                        SessionManager sessionManager = new SessionManager(LoginActivity.this);
                        sessionManager.setUid(usuario.getFirebaseUid());
                        sessionManager.setRol(usuario.getRol());
                        if (usuario.getIdSucursal() != null) {
                            sessionManager.setSucursalId(usuario.getIdSucursal());
                        }
                    }
                    String rol = (usuario != null) ? usuario.getRol() : "";
                    if ("admin".equalsIgnoreCase(rol) || "admin_sucursal".equalsIgnoreCase(rol)) {
                        irAAdminDashboard(usuario);
                    } else {
                        irAMainActivity();
                    }
                    break;
                case ERROR:
                    mostrarCargando(false);
                    // Muestra el error directamente bajo el campo de email
                    etEmail.setError(resource.message);
                    break;
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Listeners
    // ═══════════════════════════════════════════════════════════════════════════

    private void configurarListeners() {
        btnLogin.setOnClickListener(v -> intentarLogin());

        // ── Ahora sí navega a RegisterActivity ────────────────────────────────
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }

    private void intentarLogin() {
        String email    = obtenerTexto(etEmail);
        String password = obtenerTexto(etPassword);

        if (email.isEmpty()) {
            setError(etEmail, "Ingresa tu correo electrónico.");
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            setError(etEmail, "El correo no tiene un formato válido.");
            return;
        }
        if (password.isEmpty()) {
            setError(etPassword, "Ingresa tu contraseña.");
            return;
        }
        if (password.length() < 6) {
            setError(etPassword, "La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        ocultarTeclado();
        viewModel.login(email, password);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Navegación
    // ═══════════════════════════════════════════════════════════════════════════

    private void irAMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void irAAdminDashboard(UsuarioResponse usuario) {
        Intent intent = new Intent(this, AdminDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        // Pasa el nombre y la sucursal al dashboard
        intent.putExtra("nombre_sucursal", usuario.getNombre());
        if (usuario.getIdSucursal() != null) {
            intent.putExtra("id_sucursal", usuario.getIdSucursal());
        }
        startActivity(intent);
        finish();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Helpers UI
    // ═══════════════════════════════════════════════════════════════════════════

    private void mostrarCargando(boolean cargando) {
        btnLogin.setEnabled(!cargando);
        btnLogin.setText(cargando ? "" : "Iniciar Sesión");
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