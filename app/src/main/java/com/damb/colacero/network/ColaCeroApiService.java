package com.damb.colacero.network;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.POST;
import retrofit2.http.Body;

public interface ColaCeroApiService {

    //GET /sucursales/:id/tramites
    @GET("sucursales/{id}/tramites")
    Call<List<Tramite>> getTramitesPorSucursal(@Path("id") int idSucursal);

    @POST("turnos")
    Call<TurnoResponse> postTurno(@Body PedirTurnoRequest request);
}
