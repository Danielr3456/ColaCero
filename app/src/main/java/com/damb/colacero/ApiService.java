package com.damb.colacero;

import retrofit2.Call;
import retrofit2.http.GET;
import java.util.List;

public interface ApiService {
    @GET("api/sucursales")
    Call<List<Sucursal>> getSucursales();
}
