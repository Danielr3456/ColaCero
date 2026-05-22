package com.damb.colacero.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.damb.colacero.network.dto.UsuarioResponse;
import com.damb.colacero.repository.AuthRepository;
import com.damb.colacero.util.Resource;

public class RegisterViewModel extends ViewModel {

    private final AuthRepository repository = AuthRepository.getInstance();

    private final MutableLiveData<DatosRegistro> registroTrigger = new MutableLiveData<>();

    public final LiveData<Resource<UsuarioResponse>> registroResult =
            Transformations.switchMap(registroTrigger, datos ->
                    repository.registrar(datos.nombre, datos.email, datos.password)
            );

    public void registrar(String nombre, String email, String password) {
        registroTrigger.setValue(new DatosRegistro(nombre, email, password));
    }

    private static class DatosRegistro {
        final String nombre;
        final String email;
        final String password;

        DatosRegistro(String nombre, String email, String password) {
            this.nombre   = nombre;
            this.email    = email;
            this.password = password;
        }
    }
}