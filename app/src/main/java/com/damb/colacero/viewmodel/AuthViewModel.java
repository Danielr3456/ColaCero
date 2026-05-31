package com.damb.colacero.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.damb.colacero.network.dto.UsuarioResponse;
import com.damb.colacero.repository.AuthRepository;
import com.damb.colacero.util.Resource;

/**
 * ViewModel de autenticación.
 *
 * - No tiene referencia a Context ni a Activity.
 * - Expone un único LiveData que la UI observa.
 * - Delega toda la lógica al AuthRepository.
 */
public class AuthViewModel extends ViewModel {


    // Entrada de credenciales: el trigger del login
    private final AuthRepository repository = AuthRepository.getInstance();

    private final MutableLiveData<Credenciales> loginTrigger = new MutableLiveData<>();

    private final MutableLiveData<String> googleTokenTrigger = new MutableLiveData<>();

    public final MutableLiveData<Resource<String>> recuperacionResult = new MutableLiveData<>();

    public final MutableLiveData<Resource<UsuarioResponse>> googleLoginResult = new MutableLiveData<>();

    public final LiveData<Resource<UsuarioResponse>> loginResult =
            Transformations.switchMap(loginTrigger, credenciales ->
                    repository.login(credenciales.email, credenciales.password)
            );
    public void login(String email, String password) {
        loginTrigger.setValue(new Credenciales(email.trim(), password));
    }

    public void loginConGoogle(String idToken) {
        repository.loginConGoogle(idToken, googleLoginResult);
    }

    public void recuperarPassword(String email) {
        repository.recuperarPassword(email, recuperacionResult);
    }

    /** Verifica si ya hay una sesión activa (para skip de login). */
    public boolean haySessionActiva() {
        return repository.getUsuarioActual() != null;
    }

    // ─── Clase interna para el trigger ───────────────────────────────────────
    private static class Credenciales {
        final String email;
        final String password;

        Credenciales(String email, String password) {
            this.email    = email;
            this.password = password;
        }
    }
}
