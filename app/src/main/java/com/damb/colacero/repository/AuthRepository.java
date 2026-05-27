package com.damb.colacero.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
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
 *  1. Login con Firebase Auth (email + contraseña)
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
    // LOGIN: Firebase signIn → POST /usuarios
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
                    sincronizarUsuarioConApi(user, result);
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
     *  3. POST /usuarios → sincroniza con la BD propia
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
     * Actualiza el displayName en Firebase y luego llama a POST /usuarios.
     */
    private void guardarNombreEnFirebase(FirebaseUser user,
                                         String nombre,
                                         MutableLiveData<Resource<UsuarioResponse>> result) {

        UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                .setDisplayName(nombre)
                .build();

        user.updateProfile(profileUpdate)
                .addOnSuccessListener(unused ->
                        // Paso 3: sincronizar con nuestra BD
                        sincronizarUsuarioConApi(user, nombre, result)
                )
                .addOnFailureListener(e ->
                        // El perfil no se actualizó pero la cuenta sí existe
                        // Continuamos de todas formas con el nombre que nos pasaron
                        sincronizarUsuarioConApi(user, nombre, result)
                );
    }

    /**
     * POST /usuarios usando el nombre que viene de Firebase displayName.
     * Usado en el flujo de LOGIN (el nombre ya está guardado en Firebase).
     */
    private void sincronizarUsuarioConApi(FirebaseUser user,
                                          MutableLiveData<Resource<UsuarioResponse>> result) {
        String nombre = (user.getDisplayName() != null && !user.getDisplayName().isEmpty())
                ? user.getDisplayName()
                : extraerNombreDelEmail(user.getEmail());

        sincronizarUsuarioConApi(user, nombre, result);
    }

    /**
     * POST /usuarios con nombre explicito.
     * Si el POST falla (ej. usuario ya existe y el backend no hace upsert),
     * se hace fallback a GET /usuarios para buscar al usuario por firebase_uid.
     */
    private void sincronizarUsuarioConApi(FirebaseUser user,
                                          String nombre,
                                          MutableLiveData<Resource<UsuarioResponse>> result) {

        UsuarioRequest request = new UsuarioRequest(user.getUid(), user.getEmail(), nombre);

        api.registrarOActualizarUsuario(request).enqueue(new Callback<UsuarioResponse>() {
            @Override
            public void onResponse(Call<UsuarioResponse> call, Response<UsuarioResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    // POST fallo, intentar obtener datos del usuario existente
                    buscarUsuarioPorUid(user.getUid(), result);
                }
            }

            @Override
            public void onFailure(Call<UsuarioResponse> call, Throwable t) {
                // Sin conexion al POST, intentar GET como fallback
                buscarUsuarioPorUid(user.getUid(), result);
            }
        });
    }

    /**
     * Fallback: busca al usuario en GET /usuarios filtrando por firebase_uid.
     * Se usa cuando POST /usuarios falla (ej. el usuario ya existe en la BD).
     */
    private void buscarUsuarioPorUid(String uid,
                                     MutableLiveData<Resource<UsuarioResponse>> result) {

        api.getUsuarios().enqueue(new Callback<java.util.List<UsuarioResponse>>() {
            @Override
            public void onResponse(Call<java.util.List<UsuarioResponse>> call,
                                   Response<java.util.List<UsuarioResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Buscar el usuario que coincida con el uid de Firebase
                    for (UsuarioResponse u : response.body()) {
                        if (uid.equals(u.getFirebaseUid())) {
                            result.setValue(Resource.success(u));
                            return;
                        }
                    }
                    // No se encontro el usuario en la BD
                    result.setValue(Resource.error(
                            "Tu cuenta no esta registrada en el sistema. Contacta al administrador."
                    ));
                } else {
                    result.setValue(Resource.error(
                            "Error al obtener datos del perfil (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<java.util.List<UsuarioResponse>> call, Throwable t) {
                result.setValue(Resource.error(
                        "Sin conexion al servidor. Verifica tu red e intenta de nuevo."
                ));
            }
        });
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
