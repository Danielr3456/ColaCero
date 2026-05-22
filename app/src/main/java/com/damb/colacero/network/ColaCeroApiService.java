package com.damb.colacero.network;

import com.damb.colacero.network.dto.Sucursal;
import com.damb.colacero.network.dto.Tramite;
import com.damb.colacero.network.dto.UsuarioRequest;
import com.damb.colacero.network.dto.UsuarioResponse;
import com.damb.colacero.network.dto.PedirTurnoRequest;
import com.damb.colacero.network.dto.TurnoResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ColaCeroApiService {

    // ═══════════════════════════════════════════════════════════════════════════
    // A. Sucursales (Público)
    // ═══════════════════════════════════════════════════════════════════════════

    /** GET /sucursales — lista completa para el mapa y el RecyclerView */
    @GET("sucursales")
    Call<List<Sucursal>> getSucursales();

    /** GET /sucursales/:id/tramites — trámites disponibles en una sucursal */
    @GET("sucursales/{id}/tramites")
    Call<List<Tramite>> getTramitesPorSucursal(@Path("id") int idSucursal);

    // ═══════════════════════════════════════════════════════════════════════════
    // B. Usuarios
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * POST /usuarios — crea o actualiza al usuario en la BD relacional.
     * Se llama justo después del login exitoso con Firebase Auth.
     */
    @POST("usuarios")
    Call<UsuarioResponse> registrarOActualizarUsuario(@Body UsuarioRequest request);

    /** GET /usuarios — lista todos los usuarios (uso admin) */
    @GET("usuarios")
    Call<List<UsuarioResponse>> getUsuarios();

    // ═══════════════════════════════════════════════════════════════════════════
    // C. Trámites
    // ═══════════════════════════════════════════════════════════════════════════

    /** GET /tramites — todos los tipos de trámite */
    @GET("tramites")
    Call<List<Tramite>> getTramites();

    // ═══════════════════════════════════════════════════════════════════════════
    // D. Turnos (Cliente)
    // ═══════════════════════════════════════════════════════════════════════════

    /** POST /turnos — genera un turno para el cliente */
    @POST("turnos")
    Call<TurnoResponse> postTurno(@Body PedirTurnoRequest request);

    /** GET /turnos/usuario/:uid — turno activo del usuario */
    @GET("turnos/usuario/{uid}")
    Call<TurnoResponse> getTurnoActivoUsuario(@Path("uid") String uid);

    // ═══════════════════════════════════════════════════════════════════════════
    // E. Turnos (Staff)
    // ═══════════════════════════════════════════════════════════════════════════

    /** GET /turnos/sucursal/:id — cola de la sucursal */
    @GET("turnos/sucursal/{id}")
    Call<List<TurnoResponse>> getTurnosPorSucursal(@Path("id") int idSucursal);

    /** PATCH /turnos/atender-siguiente — llama al siguiente turno */
    @PATCH("turnos/atender-siguiente")
    Call<TurnoResponse> atenderSiguiente(@Body AtenderRequest body);

    /** PATCH /turnos/finalizar/:id — cierra el turno */
    @PATCH("turnos/finalizar/{id}")
    Call<Void> finalizarTurno(@Path("id") int idTurno);

    // ─── Inner DTO para PATCH atender-siguiente ───────────────────────────────
    class AtenderRequest {
        public final int ventanilla;
        public AtenderRequest(int ventanilla) { this.ventanilla = ventanilla; }
    }
}
