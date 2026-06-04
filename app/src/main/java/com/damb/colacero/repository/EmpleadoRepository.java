package com.damb.colacero.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.Empleado;
import com.damb.colacero.network.dto.EmpleadoRequest;
import com.damb.colacero.util.Resource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository de empleados.
 * Abstrae las llamadas a la API REST del ViewModel.
 */
public class EmpleadoRepository {

    private final ColaCeroApiService api;
    private static EmpleadoRepository instance;

    public static EmpleadoRepository getInstance() {
        if (instance == null) {
            instance = new EmpleadoRepository();
        }
        return instance;
    }

    private EmpleadoRepository() {
        this.api = RetrofitClient.getInstance().getApiService();
    }

    /** Obtiene los empleados de una sucursal especifica. */
    public LiveData<Resource<List<Empleado>>> getEmpleadosPorSucursal(int idSucursal) {
        MutableLiveData<Resource<List<Empleado>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.getEmpleadosPorSucursal(idSucursal).enqueue(new Callback<List<Empleado>>() {
            @Override
            public void onResponse(Call<List<Empleado>> call, Response<List<Empleado>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Error al cargar empleados (codigo " + response.code() + ")."));
                }
            }

            @Override
            public void onFailure(Call<List<Empleado>> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    /** Crea un nuevo empleado. */
    public LiveData<Resource<Empleado>> crearEmpleado(EmpleadoRequest request) {
        MutableLiveData<Resource<Empleado>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.crearEmpleado(request).enqueue(new Callback<Empleado>() {
            @Override
            public void onResponse(Call<Empleado> call, Response<Empleado> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Error al crear empleado (codigo " + response.code() + ")."));
                }
            }

            @Override
            public void onFailure(Call<Empleado> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    /** Actualiza un empleado existente. */
    public LiveData<Resource<Empleado>> actualizarEmpleado(String uid, EmpleadoRequest request) {
        MutableLiveData<Resource<Empleado>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.actualizarEmpleado(uid, request).enqueue(new Callback<Empleado>() {
            @Override
            public void onResponse(Call<Empleado> call, Response<Empleado> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Error al actualizar empleado (codigo " + response.code() + ")."));
                }
            }

            @Override
            public void onFailure(Call<Empleado> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    /** Elimina un empleado por UID (eliminacion logica). */
    public LiveData<Resource<Void>> eliminarEmpleado(String uid) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.eliminarEmpleado(uid).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    result.setValue(Resource.success(null));
                } else {
                    result.setValue(Resource.error("Error al eliminar empleado (codigo " + response.code() + ")."));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }
}
