package com.damb.colacero.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.damb.colacero.RetrofitClient;
import com.damb.colacero.network.ColaCeroApiService;
import com.damb.colacero.network.dto.Tramite;
import com.damb.colacero.util.Resource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository de tramites.
 * Abstrae todas las llamadas a la API relacionadas con tramites del ViewModel.
 * Patron Singleton: una sola instancia compartida en toda la app.
 */
public class TramiteRepository {

    private final ColaCeroApiService api;
    private static TramiteRepository instance;

    public static TramiteRepository getInstance() {
        if (instance == null) {
            instance = new TramiteRepository();
        }
        return instance;
    }

    private TramiteRepository() {
        this.api = RetrofitClient.getInstance().getApiService();
    }

    // GET /sucursales/:id/tramites
    // Devuelve la lista de tramites disponibles en una sucursal especifica.

    public LiveData<Resource<List<Tramite>>> getTramitesPorSucursal(int idSucursal) {
        MutableLiveData<Resource<List<Tramite>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.getTramitesPorSucursal(idSucursal).enqueue(new Callback<List<Tramite>>() {
            @Override
            public void onResponse(Call<List<Tramite>> call, Response<List<Tramite>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Error al cargar tramites (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<List<Tramite>> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    // POST /tramites
    // Crea un nuevo tramite y lo asocia a la sucursal y cajas indicadas.

    public LiveData<Resource<Tramite>> crearTramite(String nombre, String prefijo,
                                                     int idSucursal, List<Integer> idsCajas) {
        MutableLiveData<Resource<Tramite>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        // El endpoint de la API espera { nombre, prefijo, id_sucursal, cajas: [id, ...] }
        TramiteRequest request = new TramiteRequest(nombre, prefijo, idSucursal, idsCajas);

        api.crearTramite(request).enqueue(new Callback<Tramite>() {
            @Override
            public void onResponse(Call<Tramite> call, Response<Tramite> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Error al crear tramite (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<Tramite> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    // PUT /tramites/:id
    // Actualiza el nombre, prefijo y cajas asignadas de un tramite existente.

    public LiveData<Resource<Tramite>> actualizarTramite(int idTramite, String nombre,
                                                          String prefijo, List<Integer> idsCajas) {
        MutableLiveData<Resource<Tramite>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        TramiteRequest request = new TramiteRequest(nombre, prefijo, 0, idsCajas);

        api.actualizarTramite(idTramite, request).enqueue(new Callback<Tramite>() {
            @Override
            public void onResponse(Call<Tramite> call, Response<Tramite> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Error al actualizar tramite (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<Tramite> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    // DELETE /tramites/:id
    // Elimina un tramite por su ID.

    public LiveData<Resource<Void>> eliminarTramite(int idTramite) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        api.eliminarTramite(idTramite).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    result.setValue(Resource.success(null));
                } else {
                    result.setValue(Resource.error(
                            "Error al eliminar tramite (codigo " + response.code() + ")."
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

    public LiveData<Resource<Tramite>> actualizarEstado(int idTramite, String nuevoEstado) {
        MutableLiveData<Resource<Tramite>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        java.util.Map<String, String> body = new java.util.HashMap<>();
        body.put("estado", nuevoEstado);

        api.actualizarEstadoTramite(idTramite, body).enqueue(new Callback<Tramite>() {
            @Override
            public void onResponse(Call<Tramite> call, Response<Tramite> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error(
                            "Error al cambiar estado de tramite (codigo " + response.code() + ")."
                    ));
                }
            }

            @Override
            public void onFailure(Call<Tramite> call, Throwable t) {
                result.setValue(Resource.error("Sin conexion: " + t.getMessage()));
            }
        });

        return result;
    }

    // Clase interna que representa el body del POST y PUT de tramites.
    // El backend espera: { nombre, prefijo, id_sucursal, cajas: [id1, id2, ...] }

    public static class TramiteRequest {
        private final String       nombre;
        private final String       prefijo;
        private final int          id_sucursal;
        private final List<Integer> cajas;

        public TramiteRequest(String nombre, String prefijo, int idSucursal, List<Integer> cajas) {
            this.nombre      = nombre;
            this.prefijo     = prefijo;
            this.id_sucursal = idSucursal;
            this.cajas       = cajas;
        }
    }
}
