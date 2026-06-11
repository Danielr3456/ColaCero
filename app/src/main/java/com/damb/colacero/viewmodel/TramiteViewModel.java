package com.damb.colacero.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.damb.colacero.network.dto.Tramite;
import com.damb.colacero.repository.CajaRepository;
import com.damb.colacero.repository.TramiteRepository;
import com.damb.colacero.network.dto.Caja;
import com.damb.colacero.util.Resource;

import java.util.List;

/**
 * ViewModel de tramites para GestionTramitesActivity.
 * Expone LiveData para que la Activity observe sin importar las
 * rotaciones de pantalla o ciclos de vida del fragmento.
 */
public class TramiteViewModel extends ViewModel {

    private final TramiteRepository tramiteRepo = TramiteRepository.getInstance();
    private final CajaRepository    cajaRepo    = CajaRepository.getInstance();

    // ID de la sucursal que se esta gestionando (recibido del Intent).
    private int idSucursal = -1;

    // Trigger interno: cada vez que se le asigna un valor, switchMap dispara
    // la peticion correspondiente al repository.
    private final MutableLiveData<Integer> triggerTramites = new MutableLiveData<>();
    private final MutableLiveData<Integer> triggerCajas    = new MutableLiveData<>();

    // Lista de tramites de la sucursal actual.
    public final LiveData<Resource<List<Tramite>>> tramites =
            Transformations.switchMap(triggerTramites,
                    id -> tramiteRepo.getTramitesPorSucursal(id));

    // Lista de cajas de la sucursal (usada para poblar los Spinners de crear/editar).
    public final LiveData<Resource<List<Caja>>> cajas =
            Transformations.switchMap(triggerCajas,
                    id -> cajaRepo.getCajasPorSucursal(id));

    // Resultado de operaciones de escritura: crear y actualizar tramite.
    private final MutableLiveData<LiveData<Resource<Tramite>>> _opTramite = new MutableLiveData<>();
    public final LiveData<Resource<Tramite>> resultadoOperacion =
            Transformations.switchMap(_opTramite, liveData -> liveData);

    // Resultado de la operacion de eliminar tramite.
    private final MutableLiveData<LiveData<Resource<Void>>> _opEliminar = new MutableLiveData<>();
    public final LiveData<Resource<Void>> resultadoEliminar =
            Transformations.switchMap(_opEliminar, liveData -> liveData);

    // Establece la sucursal y lanza las dos peticiones iniciales:
    // la lista de tramites y la lista de cajas (para el Spinner).
    public void setSucursalYCargar(int idSucursal) {
        this.idSucursal = idSucursal;
        cargarTramites();
        cargarCajas();
    }

    // Recarga solo la lista de tramites. Se llama despues de crear/editar/eliminar.
    public void cargarTramites() {
        if (idSucursal != -1) {
            triggerTramites.setValue(idSucursal);
        }
    }

    // Recarga la lista de cajas. Se llama en setSucursalYCargar y en el
    // boton "Reintentar" si la carga inicial fallo.
    public void cargarCajas() {
        if (idSucursal != -1) {
            triggerCajas.setValue(idSucursal);
        }
    }

    // Crea un nuevo tramite con el nombre, prefijo y lista de IDs de cajas asignadas.
    public void crearTramite(String nombre, String prefijo, List<Integer> idsCajas) {
        _opTramite.setValue(
                tramiteRepo.crearTramite(nombre, prefijo, idSucursal, idsCajas)
        );
    }

    // Actualiza un tramite existente. Se le pasa el ID del tramite a editar.
    public void actualizarTramite(int idTramite, String nombre,
                                   String prefijo, List<Integer> idsCajas) {
        _opTramite.setValue(
                tramiteRepo.actualizarTramite(idTramite, nombre, prefijo, idsCajas)
        );
    }

    // Elimina un tramite por su ID.
    public void cambiarEstado(int idTramite, String nuevoEstado) {
        _opTramite.setValue(tramiteRepo.actualizarEstado(idTramite, nuevoEstado));
    }

    public void eliminarTramite(int idTramite) {
        _opEliminar.setValue(tramiteRepo.eliminarTramite(idTramite));
    }
}
