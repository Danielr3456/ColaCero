package com.damb.colacero.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.DashboardReporteResponse;
import com.damb.colacero.util.Resource;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repositorio de reportes.
 * Abstrae las llamadas a la API REST del ViewModel para la obtencion de estadisticas.
 */
public class ReporteRepository {

    private final ColaCeroApiService api;
    private static ReporteRepository instance;

    public static ReporteRepository getInstance() {
        if (instance == null) {
            instance = new ReporteRepository();
        }
        return instance;
    }

    private ReporteRepository() {
        this.api = RetrofitClient.getInstance().getApiService();
    }

    /**
     * Obtiene todos los reportes de una sucursal en un solo payload estructurado.
     */
    public LiveData<Resource<DashboardReporteResponse>> getReportesSucursal(int idSucursal) {
        MutableLiveData<Resource<DashboardReporteResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.getReportesSucursal(idSucursal).enqueue(new Callback<DashboardReporteResponse>() {
            @Override
            public void onResponse(Call<DashboardReporteResponse> call, Response<DashboardReporteResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Error al cargar reportes (codigo " + response.code() + ")."));
                }
            }

            @Override
            public void onFailure(Call<DashboardReporteResponse> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }
}
