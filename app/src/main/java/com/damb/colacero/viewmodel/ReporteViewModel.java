package com.damb.colacero.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.damb.colacero.network.dto.DashboardReporteResponse;
import com.damb.colacero.repository.ReporteRepository;
import com.damb.colacero.util.Resource;

/**
 * ViewModel para la pantalla de reportes.
 * Expone datos observables y maneja los disparadores para actualizar los datos.
 */
public class ReporteViewModel extends ViewModel {

    private final ReporteRepository repository;
    private final MutableLiveData<Integer> idSucursalTrigger = new MutableLiveData<>();
    private final LiveData<Resource<DashboardReporteResponse>> reportesResult;

    public ReporteViewModel() {
        this.repository = ReporteRepository.getInstance();

        // Al actualizar el ID de la sucursal, reactivamos la llamada al repositorio
        this.reportesResult = Transformations.switchMap(idSucursalTrigger, repository::getReportesSucursal);
    }

    /**
     * Inicia o fuerza la recarga de los reportes para la sucursal indicada.
     */
    public void cargarReportes(int idSucursal) {
        idSucursalTrigger.setValue(idSucursal);
    }

    /**
     * Retorna el LiveData con el recurso de la peticion de reportes.
     */
    public LiveData<Resource<DashboardReporteResponse>> getReportesResult() {
        return reportesResult;
    }
}
