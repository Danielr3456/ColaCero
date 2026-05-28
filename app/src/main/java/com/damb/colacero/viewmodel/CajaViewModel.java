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

    // ID de la sucursal que se esta gestionando
    private int idSucursal = 1;

    // Trigger para recargar la lista (envia el idSucursal)
    private final MutableLiveData<Integer> recargarTrigger = new MutableLiveData<>();

    // Lista de cajas — se actualiza cada vez que recargarTrigger emite
    public final LiveData<Resource<List<Caja>>> cajas =
            Transformations.switchMap(recargarTrigger, id -> repository.getCajasPorSucursal(id));

    // Resultado de operaciones individuales (crear, actualizar, cambiar estado)
    private final MutableLiveData<LiveData<Resource<Caja>>>   _operacionCaja   = new MutableLiveData<>();
    private final MutableLiveData<LiveData<Resource<Void>>>   _operacionDelete = new MutableLiveData<>();

    public final LiveData<Resource<Caja>> resultadoOperacion =
            Transformations.switchMap(_operacionCaja, liveData -> liveData);

    public final LiveData<Resource<Void>> resultadoEliminar =
            Transformations.switchMap(_operacionDelete, liveData -> liveData);

    // ═══════════════════════════════════════════════════════════════════════════
    // Acciones publicas
    // ═══════════════════════════════════════════════════════════════════════════

    /** Establece la sucursal y carga las cajas. */
    public void setSucursalYCargar(int idSucursal) {
        this.idSucursal = idSucursal;
        cargarCajas();
    }

    /** Recarga la lista de cajas de la sucursal actual. */
    public void cargarCajas() {
        recargarTrigger.setValue(idSucursal);
    }

    /** Crea una nueva caja con el nombre dado en la sucursal actual. */
    public void crearCaja(String nombre) {
        CajaRequest request = new CajaRequest(nombre, idSucursal, "ACTIVA");
        _operacionCaja.setValue(repository.crearCaja(request));
    }

    /** Actualiza el nombre de una caja existente. */
    public void actualizarCaja(int idCaja, String nuevoNombre, String estadoActual) {
        CajaRequest request = new CajaRequest(nuevoNombre, idSucursal, estadoActual);
        _operacionCaja.setValue(repository.actualizarCaja(idCaja, request));
    }

    /** Elimina una caja por su ID. */
    public void eliminarCaja(int idCaja) {
        _operacionDelete.setValue(repository.eliminarCaja(idCaja));
    }

    /** Cambia el estado de una caja entre ACTIVA e INACTIVA. */
    public void cambiarEstado(int idCaja, String nombre, String nuevoEstado) {
        _operacionCaja.setValue(
                repository.cambiarEstado(idCaja, nombre, nuevoEstado)
        );
    }
}
