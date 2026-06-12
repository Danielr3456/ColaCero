package com.damb.colacero.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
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

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;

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
    private TextView          tvForgotPassword;
    private MaterialButton    btnGoogle;
    private GoogleSignInClient mGoogleSignInClient;
    private static final int RC_SIGN_IN = 9001;


    // ─── ViewModel ────────────────────────────────────────────────────────────
    private AuthViewModel viewModel;
    private String passwordIngresada = "";

    // ═══════════════════════════════════════════════════════════════════════════
    // Lifecycle
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Si ya hay sesión activa, saltar directo a la pantalla correspondiente
        if (viewModel.haySessionActiva()) {
            com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && !user.isEmailVerified()) {
                Intent intent = new Intent(this, EmailVerificationActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return;
            }
            redirigirSegunCache();
            return;
        }
        setContentView(R.layout.login);
        bindViews();
        observarViewModel();
        configurarListeners();
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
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
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        btnGoogle   = findViewById(R.id.btnGoogle);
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
                    
                    guardarDatosLocales(usuario);

                    if ("password123".equals(passwordIngresada) && "empleado".equalsIgnoreCase(rol)) {
                        Intent intent = new Intent(LoginActivity.this, CambiarPasswordActivity.class);
                        startActivity(intent);
                        finish();
                        return;
                    }

                    if ("admin".equalsIgnoreCase(rol) || "admin_sucursal".equalsIgnoreCase(rol)) {
                        irAAdminDashboard(usuario);
                    } else if ("empleado".equalsIgnoreCase(rol)) {
                        irAEmpleadoDashboard(usuario);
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

        viewModel.recuperacionResult.observe(this, resource -> {
            if(resource == null) return;
            switch (resource.status) {
                case SUCCESS:
                    Toast.makeText(this, resource.data, Toast.LENGTH_LONG).show();
                    break;
                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });

        viewModel.googleLoginResult.observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    mostrarCargando(true);
                    break;
                case SUCCESS:
                    mostrarCargando(false);
                    UsuarioResponse usuario = resource.data;
                    if (usuario != null) {
                        SessionManager sessionManager = new SessionManager(LoginActivity.this);
                        sessionManager.setUid(usuario.getFirebaseUid());
                        sessionManager.setRol(usuario.getRol());
                        if (usuario.getIdSucursal() != null) {
                            sessionManager.setSucursalId(usuario.getIdSucursal());
                        }

                        String rol = usuario.getRol() != null ? usuario.getRol() : "";
                        if ("admin".equalsIgnoreCase(rol) || "admin_sucursal".equalsIgnoreCase(rol)) {
                            irAAdminDashboard(usuario);
                        } else if ("empleado".equalsIgnoreCase(rol)) {
                            irAEmpleadoDashboard(usuario);
                        } else {
                            irAMainActivity();
                        }
                    }
                    break;
                case ERROR:
                    mostrarCargando(false);
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                    mGoogleSignInClient.signOut();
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

        tvForgotPassword.setOnClickListener(v -> mostrarDialogoRecuperacion());

        btnGoogle.setOnClickListener(v -> {mostrarCargando(true);
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });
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
        passwordIngresada = password;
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
        
        if (usuario != null) {
            intent.putExtra("nombre_sucursal", usuario.getNombre());
            if (usuario.getIdSucursal() != null) {
                intent.putExtra("id_sucursal", usuario.getIdSucursal());
            }
        } else {
            // Recuperar de caché si usuario es null (ej. offline autologin)
            android.content.SharedPreferences prefs = getSharedPreferences("ColaCeroPrefs", MODE_PRIVATE);
            intent.putExtra("nombre_sucursal", prefs.getString("user_nombre", "Admin"));
            int idSucursal = prefs.getInt("user_id_sucursal", -1);
            if (idSucursal != -1) {
                intent.putExtra("id_sucursal", idSucursal);
            }
        }
        startActivity(intent);
        finish();
    }

    private void irAEmpleadoDashboard(UsuarioResponse usuario) {
        Intent intent = new Intent(this, EmpleadoDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void mostrarDialogoRecuperacion() {
        String correoActual = obtenerTexto(etEmail);

        // Crear un EditText programáticamente para el diálogo
        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        input.setHint("correo@ejemplo.com");
        if (!correoActual.isEmpty()) input.setText(correoActual);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Recuperar contraseña")
                .setMessage("Ingresa tu correo para recibir un enlace de recuperación:")
                .setView(input)
                .setPositiveButton("Enviar", (dialog, which) -> {
                    String emailRecuperacion = input.getText().toString().trim();
                    if(!emailRecuperacion.isEmpty()) {
                        viewModel.recuperarPassword(emailRecuperacion);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void guardarDatosLocales(UsuarioResponse usuario) {
        if (usuario == null) return;
        android.content.SharedPreferences.Editor editor = getSharedPreferences("ColaCeroPrefs", MODE_PRIVATE).edit();
        editor.putString("user_rol", usuario.getRol());
        editor.putString("user_nombre", usuario.getNombre());
        if (usuario.getIdSucursal() != null) {
            editor.putInt("user_id_sucursal", usuario.getIdSucursal());
        }
        editor.apply();
    }

    private void redirigirSegunCache() {
        android.content.SharedPreferences prefs = getSharedPreferences("ColaCeroPrefs", MODE_PRIVATE);
        String rol = prefs.getString("user_rol", "cliente"); // por defecto cliente
        
        if ("admin".equalsIgnoreCase(rol) || "admin_sucursal".equalsIgnoreCase(rol)) {
            irAAdminDashboard(null);
        } else if ("empleado".equalsIgnoreCase(rol)) {
            irAEmpleadoDashboard(null);
        } else {
            irAMainActivity();
        }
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

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null && account.getIdToken() != null) {
                    viewModel.loginConGoogle(account.getIdToken());
                }
            } catch (ApiException e) {
                mostrarCargando(false);
                Toast.makeText(this, "Fallo al conectar con Google: " + e.getStatusCode(), Toast.LENGTH_SHORT).show();
            }
        }
    }
}