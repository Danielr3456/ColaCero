package com.damb.colacero.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.damb.colacero.network.dto.Sucursal;
import com.damb.colacero.repository.SucursalRepository;
import com.damb.colacero.util.Resource;

import java.util.List;

/**
 * ViewModel de sucursales para MainActivity.
 */
public class SucursalViewModel extends ViewModel {

    private final SucursalRepository repository = SucursalRepository.getInstance();

    private final MutableLiveData<Boolean> recargarTrigger = new MutableLiveData<>();

    public final LiveData<Resource<List<Sucursal>>> sucursales =
            Transformations.switchMap(recargarTrigger, trigger ->
                    repository.getSucursales()
            );

    public SucursalViewModel() {
        // Carga automática al crear el ViewModel
        cargarSucursales();
    }

    public void cargarSucursales() {
        recargarTrigger.setValue(true);
    }
}
