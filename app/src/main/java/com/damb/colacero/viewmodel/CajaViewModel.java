package com.damb.colacero.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.damb.colacero.network.dto.Caja;
import com.damb.colacero.network.dto.CajaRequest;
import com.damb.colacero.repository.CajaRepository;
import com.damb.colacero.util.Resource;

import java.util.List;

/**
 * ViewModel de cajas para GestionCajasActivity.
 * Expone LiveData observables para la UI.
 */
public class CajaViewModel extends ViewModel {

    private final CajaRepository repository = CajaRepository.getInstance();

    // Trigger para recargar la lista
    private final MutableLiveData<Boolean> recargarTrigger = new MutableLiveData<>();

    // Lista de cajas — se actualiza cada vez que recargarTrigger emite
    public final LiveData<Resource<List<Caja>>> cajas =
            Transformations.switchMap(recargarTrigger, trigger -> repository.getCajas());

    // Resultado de operaciones individuales (crear, actualizar, eliminar, cambiar estado)
    private final MutableLiveData<LiveData<Resource<Caja>>>   _operacionCaja   = new MutableLiveData<>();
    private final MutableLiveData<LiveData<Resource<Void>>>   _operacionDelete = new MutableLiveData<>();

    public final LiveData<Resource<Caja>> resultadoOperacion =
            Transformations.switchMap(_operacionCaja, liveData -> liveData);

    public final LiveData<Resource<Void>> resultadoEliminar =
            Transformations.switchMap(_operacionDelete, liveData -> liveData);

    public CajaViewModel() {
        cargarCajas();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Acciones publicas
    // ═══════════════════════════════════════════════════════════════════════════

    public void cargarCajas() {
        recargarTrigger.setValue(true);
    }

    /** Crea una nueva caja con el numero dado en la sucursal especificada. */
    public void crearCaja(int numeroCaja, int idSucursal) {
        CajaRequest request = new CajaRequest(numeroCaja, idSucursal, "ACTIVA");
        _operacionCaja.setValue(repository.crearCaja(request));
    }

    /** Actualiza solo el numero de caja (nombre) de una caja existente. */
    public void actualizarCaja(int idCaja, int nuevoNumero, int idSucursal, String estadoActual) {
        CajaRequest request = new CajaRequest(nuevoNumero, idSucursal, estadoActual);
        _operacionCaja.setValue(repository.actualizarCaja(idCaja, request));
    }

    /** Elimina una caja por su ID. */
    public void eliminarCaja(int idCaja) {
        _operacionDelete.setValue(repository.eliminarCaja(idCaja));
    }

    /** Cambia el estado de una caja entre ACTIVA e INACTIVA. */
    public void cambiarEstado(int idCaja, int numeroCaja, int idSucursal, String nuevoEstado) {
        _operacionCaja.setValue(
                repository.cambiarEstado(idCaja, numeroCaja, idSucursal, nuevoEstado)
        );
    }
}
