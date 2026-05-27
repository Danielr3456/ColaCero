package com.damb.colacero.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.Caja;
import com.damb.colacero.network.dto.CajaRequest;
import com.damb.colacero.util.Resource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository de cajas.
 * Abstrae las llamadas a la API REST del ViewModel.
 */
public class CajaRepository {

    private final ColaCeroApiService api;
    private static CajaRepository instance;

    public static CajaRepository getInstance() {
        if (instance == null) {
            instance = new CajaRepository();
        }
        return instance;
    }

    private CajaRepository() {
        this.api = RetrofitClient.getInstance().getApiService();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // GET /cajas
    // ═══════════════════════════════════════════════════════════════════════════

    /** Obtiene la lista completa de cajas. */
    public LiveData<Resource<List<Caja>>> getCajas() {
        MutableLiveData<Resource<List<Caja>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.getCajas().enqueue(new Callback<List<Caja>>() {
            @Override
            public void onResponse(Call<List<Caja>> call, Response<List<Caja>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Error al cargar cajas (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<List<Caja>> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // POST /cajas
    // ═══════════════════════════════════════════════════════════════════════════

    /** Crea una nueva caja. */
    public LiveData<Resource<Caja>> crearCaja(CajaRequest request) {
        MutableLiveData<Resource<Caja>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.crearCaja(request).enqueue(new Callback<Caja>() {
            @Override
            public void onResponse(Call<Caja> call, Response<Caja> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Error al crear caja (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<Caja> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PUT /cajas/:id
    // ═══════════════════════════════════════════════════════════════════════════

    /** Actualiza el numero de caja. */
    public LiveData<Resource<Caja>> actualizarCaja(int idCaja, CajaRequest request) {
        MutableLiveData<Resource<Caja>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.actualizarCaja(idCaja, request).enqueue(new Callback<Caja>() {
            @Override
            public void onResponse(Call<Caja> call, Response<Caja> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Error al actualizar caja (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<Caja> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // DELETE /cajas/:id
    // ═══════════════════════════════════════════════════════════════════════════

    /** Elimina una caja por ID. */
    public LiveData<Resource<Void>> eliminarCaja(int idCaja) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.eliminarCaja(idCaja).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    result.setValue(Resource.success(null));
                } else {
                    result.setValue(Resource.error(
                            "Error al eliminar caja (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PATCH estado — reutiliza PUT con el mismo body cambiando estado
    // ═══════════════════════════════════════════════════════════════════════════

    /** Cambia el estado de una caja (ACTIVA <-> INACTIVA). */
    public LiveData<Resource<Caja>> cambiarEstado(int idCaja, int numeroCaja, int idSucursal, String nuevoEstado) {
        CajaRequest request = new CajaRequest(numeroCaja, idSucursal, nuevoEstado);
        return actualizarCaja(idCaja, request);
    }
}
