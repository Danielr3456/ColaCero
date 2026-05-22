package com.damb.colacero.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.dto.Sucursal;
import com.damb.colacero.util.Resource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository de sucursales.
 * Abstrae el origen de datos (API REST) de la capa ViewModel.
 */
public class SucursalRepository {

    private final ColaCeroApiService api;

    private static SucursalRepository instance;

    public static SucursalRepository getInstance() {
        if (instance == null) {
            instance = new SucursalRepository();
        }
        return instance;
    }

    private SucursalRepository() {
        this.api = RetrofitClient.getInstance().getApiService();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // GET /sucursales
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Obtiene la lista completa de sucursales.
     * Emite: loading → success(List<Sucursal>) | error(mensaje)
     */
    public LiveData<Resource<List<Sucursal>>> getSucursales() {

        MutableLiveData<Resource<List<Sucursal>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.getSucursales().enqueue(new Callback<List<Sucursal>>() {
            @Override
            public void onResponse(Call<List<Sucursal>> call, Response<List<Sucursal>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Error al cargar sucursales (código " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<List<Sucursal>> call, Throwable t) {
                result.setValue(Resource.error("Sin conexión: " + t.getMessage()));
            }
        });

        return result;
    }
}