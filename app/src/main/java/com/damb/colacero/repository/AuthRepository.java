package com.damb.colacero.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.AuthCredential;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.dto.UsuarioRequest;
import com.damb.colacero.network.dto.UsuarioResponse;
import com.damb.colacero.util.Resource;
import com.google.firebase.auth.UserProfileChangeRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository de autenticación.
 *
 * Responsabilidades:
 *  1. Login con Firebase Auth (email + contraseña y Google)
 *  2. POST /usuarios para registrar/actualizar al usuario en la BD propia
 *
 * El ViewModel nunca habla directamente con Firebase ni con Retrofit.
 */
public class AuthRepository {
    private final FirebaseAuth       firebaseAuth;
    private final ColaCeroApiService api;

    private static AuthRepository instance;

    public static AuthRepository getInstance() {
        if (instance == null) instance = new AuthRepository();
        return instance;
    }

    private AuthRepository() {
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.api          = RetrofitClient.getInstance().getApiService();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // LOGIN: Firebase signIn → GET /usuarios/:uid
    // ═══════════════════════════════════════════════════════════════════════════

    public LiveData<Resource<UsuarioResponse>> login(String email, String password) {
        MutableLiveData<Resource<UsuarioResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        result.setValue(Resource.error("No se pudo obtener el usuario de Firebase."));
                        return;
                    }

                    // VALIDAR CORREO CONFIRMADO
                    if (user.isEmailVerified()) {
                        obtenerPerfilUsuario(user.getUid(), result);
                    } else {
                        firebaseAuth.signOut(); // Desconectar para no dejar la sesión "a medias"
                        result.setValue(Resource.error("Por favor, verifica tu correo electrónico antes de iniciar sesión."));
                    }
                })
                .addOnFailureListener(e ->
                        result.setValue(Resource.error(traducirErrorFirebase(e.getMessage())))
                );

        return result;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // REGISTRO: Firebase createUser → setDisplayName → POST /usuarios
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Flujo completo de registro:
     *  1. createUserWithEmailAndPassword → crea la cuenta en Firebase Auth
     *  2. updateProfile → guarda el nombre visible en Firebase
     *  3. POST /usuarios → crea el usuario en la BD propia
     *
     * Emite: loading → success(UsuarioResponse) | error(mensaje)
     */
    public LiveData<Resource<UsuarioResponse>> registrar(String nombre,
                                                         String email,
                                                         String password) {
        MutableLiveData<Resource<UsuarioResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        // Paso 1: crear cuenta en Firebase
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user == null) {
                        result.setValue(Resource.error("Error inesperado al crear la cuenta."));
                        return;
                    }

                    // ENVIAR CORREO DE VERIFICACIÓN
                    user.sendEmailVerification();

                    // Paso 2: guardar el nombre en el perfil de Firebase
                    guardarNombreEnFirebase(user, nombre, result);
                })
                .addOnFailureListener(e ->
                        result.setValue(Resource.error(traducirErrorFirebase(e.getMessage())))
                );

        return result;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Helpers privados
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * GET /usuarios/:uid — obtiene el perfil del usuario sin modificar nada.
     * Usado en el flujo de LOGIN.
     */
    private void obtenerPerfilUsuario(String uid,
                                      MutableLiveData<Resource<UsuarioResponse>> result) {

        api.getUsuarioPorUid(uid).enqueue(new Callback<UsuarioResponse>() {
            @Override
            public void onResponse(Call<UsuarioResponse> call, Response<UsuarioResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else if (response.code() == 404) {
                    result.setValue(Resource.error(
                            "Tu cuenta no esta registrada en el sistema. Contacta al administrador."
                    ));
                } else {
                    result.setValue(Resource.error(
                            "Error al obtener perfil (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<UsuarioResponse> call, Throwable t) {
                result.setValue(Resource.error(
                        "Sin conexion al servidor. Verifica tu red e intenta de nuevo."
                ));
            }
        });
    }

    /**
     * Actualiza el displayName en Firebase y luego llama a POST /usuarios.
     * Solo se usa durante REGISTRO.
     */
    private void guardarNombreEnFirebase(FirebaseUser user,
                                         String nombre,
                                         MutableLiveData<Resource<UsuarioResponse>> result) {

        UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                .setDisplayName(nombre)
                .build();

        user.updateProfile(profileUpdate)
                .addOnSuccessListener(unused ->
                        // Paso 3: crear en nuestra BD
                        crearUsuarioEnApi(user, nombre, result)
                )
                .addOnFailureListener(e ->
                        // El perfil no se actualizo pero la cuenta si existe
                        crearUsuarioEnApi(user, nombre, result)
                );
    }

    /**
     * POST /usuarios — crea el usuario nuevo en la BD.
     * Solo se usa durante REGISTRO.
     */
    private void crearUsuarioEnApi(FirebaseUser user,
                                   String nombre,
                                   MutableLiveData<Resource<UsuarioResponse>> result) {

        UsuarioRequest request = new UsuarioRequest(user.getUid(), user.getEmail(), nombre);

        api.registrarOActualizarUsuario(request).enqueue(new Callback<UsuarioResponse>() {
            @Override
            public void onResponse(Call<UsuarioResponse> call, Response<UsuarioResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Cuenta creada pero error al guardar perfil (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<UsuarioResponse> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion al servidor."));
            }
        });
    }

    public void loginConGoogle(String idToken, MutableLiveData<Resource<UsuarioResponse>> result) {
        result.setValue(Resource.loading());

        // 1. Crear credencial de Firebase usando el token de Google
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);

        // 2. Iniciar sesión en Firebase
        firebaseAuth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        // ÉXITO: Aquí deberías llamar a tu API para verificar si el usuario ya existe
                        // en tu base de datos PostgreSQL/Backend, o registrarlo si es nuevo.
                        // Por ahora, simulamos que llamamos a tu método existente:
                        obtenerPerfilUsuario(user.getUid(), result);
                    }
                })
                .addOnFailureListener(e -> {
                    result.setValue(Resource.error("Error en Firebase con Google: " + e.getMessage()));
                });
    }

    //Pa recuperar contrasena
    public void recuperarPassword(String email, MutableLiveData<Resource<String>> result) {
        result.setValue(Resource.loading());
        firebaseAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> result.setValue(Resource.success("Correo de recuperación enviado.")))
                .addOnFailureListener(e -> result.setValue(Resource.error(traducirErrorFirebase(e.getMessage()))));
    }

    // ─── Utilidades ───────────────────────────────────────────────────────────

    private String extraerNombreDelEmail(String email) {
        if (email == null) return "Usuario";
        return email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
    }

    /**
     * Traduce los errores técnicos de Firebase a mensajes en español
     * comprensibles para el usuario final.
     */
    private String traducirErrorFirebase(String error) {
        if (error == null) return "Error desconocido. Intenta de nuevo.";
        if (error.contains("email address is already in use"))
            return "Ese correo ya tiene una cuenta. ¿Quieres iniciar sesión?";
        if (error.contains("password is invalid") || error.contains("wrong password"))
            return "Contraseña incorrecta.";
        if (error.contains("no user record") || error.contains("user not found"))
            return "No existe una cuenta con ese correo.";
        if (error.contains("network"))
            return "Sin conexión a internet. Verifica tu red.";
        if (error.contains("badly formatted") || error.contains("email address is badly"))
            return "El correo no tiene un formato válido.";
        if (error.contains("weak password") || error.contains("least 6"))
            return "La contraseña debe tener al menos 6 caracteres.";
        if (error.contains("too many requests"))
            return "Demasiados intentos fallidos. Espera unos minutos.";
        return "Error de autenticación. Intenta de nuevo.";
    }

    // ─── Sesión ───────────────────────────────────────────────────────────────

    public FirebaseUser getUsuarioActual() { return firebaseAuth.getCurrentUser(); }

    public void cerrarSesion() { firebaseAuth.signOut(); }
}
