package com.damb.colacero.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.damb.colacero.network.dto.Empleado;
import com.damb.colacero.network.dto.EmpleadoRequest;
import com.damb.colacero.repository.EmpleadoRepository;
import com.damb.colacero.util.Resource;

import java.util.List;

/**
 * ViewModel de empleados para GestionEmpleadosActivity.
 * Expone LiveData observables para la UI.
 */
public class EmpleadoViewModel extends ViewModel {

    private final EmpleadoRepository repository = EmpleadoRepository.getInstance();

    // ID de la sucursal que se esta gestionando
    private int idSucursal = 1;

    // Trigger para recargar la lista (envia el idSucursal)
    private final MutableLiveData<Integer> recargarTrigger = new MutableLiveData<>();

    // Lista de empleados — se actualiza cada vez que recargarTrigger emite
    public final LiveData<Resource<List<Empleado>>> empleados =
            Transformations.switchMap(recargarTrigger, id -> repository.getEmpleadosPorSucursal(id));

    // Resultado de operaciones individuales (crear, actualizar, cambiar estado)
    private final MutableLiveData<LiveData<Resource<Empleado>>> _operacionEmpleado = new MutableLiveData<>();
    private final MutableLiveData<LiveData<Resource<Void>>> _operacionDelete = new MutableLiveData<>();

    public final LiveData<Resource<Empleado>> resultadoOperacion =
            Transformations.switchMap(_operacionEmpleado, liveData -> liveData);

    public final LiveData<Resource<Void>> resultadoEliminar =
            Transformations.switchMap(_operacionDelete, liveData -> liveData);

    /** Establece la sucursal y carga los empleados. */
    public void setSucursalYCargar(int idSucursal) {
        this.idSucursal = idSucursal;
        cargarEmpleados();
    }

    /** Recarga la lista de empleados de la sucursal actual. */
    public void cargarEmpleados() {
        recargarTrigger.setValue(idSucursal);
    }

    /** Crea un nuevo empleado. */
    public void crearEmpleado(String nombre, String email, Integer idCaja) {
        EmpleadoRequest request = new EmpleadoRequest(nombre, email, idCaja, idSucursal, "ACTIVO");
        _operacionEmpleado.setValue(repository.crearEmpleado(request));
    }

    /** Actualiza los datos de un empleado. */
    public void actualizarEmpleado(String uid, String nombre, String email, Integer idCaja, String estado) {
        EmpleadoRequest request = new EmpleadoRequest(nombre, email, idCaja, idSucursal, estado);
        _operacionEmpleado.setValue(repository.actualizarEmpleado(uid, request));
    }

    /** Realiza la eliminacion logica de un empleado. */
    public void eliminarEmpleado(String uid) {
        _operacionDelete.setValue(repository.eliminarEmpleado(uid));
    }
}
