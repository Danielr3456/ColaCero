package com.damb.colacero.network;

import com.damb.colacero.network.dto.AtenderSiguienteRequest;
import com.damb.colacero.network.dto.Caja;
import com.damb.colacero.network.dto.CajaRequest;
import com.damb.colacero.network.dto.CancelarTurnoRequest;
import com.damb.colacero.network.dto.EditarSucursalRequest;
import com.damb.colacero.network.dto.Sucursal;
import com.damb.colacero.network.dto.Tramite;
import com.damb.colacero.network.dto.UsuarioRequest;
import com.damb.colacero.network.dto.UsuarioResponse;
import com.damb.colacero.network.dto.PedirTurnoRequest;
import com.damb.colacero.network.dto.TurnoResponse;
import com.damb.colacero.network.dto.Empleado;
import com.damb.colacero.network.dto.EmpleadoRequest;
import com.damb.colacero.network.dto.ActualizarPerfilRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ColaCeroApiService {

    // A. Sucursales (Público)

    /** GET /sucursales — lista completa para el mapa y el RecyclerView */
    @GET("sucursales")
    Call<List<Sucursal>> getSucursales();

    /** GET /sucursales/:id — datos completos de una sucursal */
    @GET("sucursales/{id}")
    Call<Sucursal> getSucursalPorId(@Path("id") int idSucursal);

    /** PUT /sucursales/:id — actualizar horario, días y logo */
    @PUT("sucursales/{id}")
    Call<Sucursal> actualizarSucursal(@Path("id") int idSucursal, @Body EditarSucursalRequest body);

    /** GET /sucursales/:id/tramites — trámites disponibles en una sucursal */
    @GET("sucursales/{id}/tramites")
    Call<List<Tramite>> getTramitesPorSucursal(@Path("id") int idSucursal);

    // B. Usuarios

    /**
     * POST /usuarios — crea o actualiza al usuario en la BD relacional.
     * Solo usar para REGISTRO de nuevos usuarios.
     */
    @POST("usuarios")
    Call<UsuarioResponse> registrarOActualizarUsuario(@Body UsuarioRequest request);

    /** GET /usuarios — lista todos los usuarios (uso admin) */
    @GET("usuarios")
    Call<List<UsuarioResponse>> getUsuarios();

    /** GET /usuarios/:uid — obtiene un usuario por su firebase_uid (para login) */
    @GET("usuarios/{uid}")
    Call<UsuarioResponse> getUsuarioPorUid(@Path("uid") String firebaseUid);

    /** PUT /usuarios/:uid — actualiza el perfil del usuario (nombre, foto_url, limite_notificacion) */
    @PUT("usuarios/{uid}")
    Call<UsuarioResponse> actualizarPerfil(@Path("uid") String uid, @Body ActualizarPerfilRequest request);

    // C. Trámites

    /** GET /tramites — todos los tipos de trámite */
    @GET("tramites")
    Call<List<Tramite>> getTramites();

    /** POST /tramites — crea un tramite y lo asocia a una sucursal y cajas */
    @POST("tramites")
    Call<Tramite> crearTramite(@Body Object request);

    /** PUT /tramites/:id — actualiza nombre, prefijo y cajas de un tramite */
    @PUT("tramites/{id}")
    Call<Tramite> actualizarTramite(@Path("id") int idTramite, @Body Object request);

    /** DELETE /tramites/:id — elimina un tramite */
    @DELETE("tramites/{id}")
    Call<Void> eliminarTramite(@Path("id") int idTramite);

    /** PATCH /tramites/:id/estado — actualiza el estado de un tramite */
    @retrofit2.http.PATCH("tramites/{id}/estado")
    Call<Tramite> actualizarEstadoTramite(@Path("id") int idTramite, @Body java.util.Map<String, String> body);

    // D. Turnos (Cliente)

    /** POST /turnos — genera un turno para el cliente */
    @POST("turnos")
    Call<TurnoResponse> postTurno(@Body PedirTurnoRequest request);

    /** GET /turnos/usuario/:uid — turno activo del usuario */
    @GET("turnos/usuario/{uid}")
    Call<TurnoResponse> getTurnoActivoUsuario(@Path("uid") String uid);

    /** GET /turnos/usuario/:uid/historial — historial completo de turnos del usuario */
    @GET("turnos/usuario/{uid}/historial")
    Call<List<TurnoResponse>> getHistorialUsuario(@Path("uid") String uid);


    // E. Turnos (Empleado)

    /** GET /turnos/sucursal/:id — cola de la sucursal (solo estado 'esperando') */
    @GET("turnos/sucursal/{id}")
    Call<List<TurnoResponse>> getTurnosPorSucursal(@Path("id") int idSucursal);

    /**
     * PATCH /turnos/atender-siguiente
     * Body: { id_sucursal, firebase_uid }
     * Retorna el turno que quedó asignado al empleado.
     */
    @PATCH("turnos/atender-siguiente")
    Call<TurnoResponse> atenderSiguiente(@Body AtenderSiguienteRequest body);

    /** PATCH /turnos/finalizar/:id — cierra el turno con hora_fin */
    @PATCH("turnos/finalizar/{id}")
    Call<Void> finalizarTurno(@Path("id") int idTurno);

    /**
     * PATCH /turnos/cancelar/:id
     * Body: { firebase_uid }
     * Pone estado='cancelado', hora_fin=NOW(), atendido_por=empleado
     */
    @PATCH("turnos/cancelar/{id}")
    Call<Void> cancelarTurno(@Path("id") int idTurno, @Body CancelarTurnoRequest body);

    // F. Cajas (Admin)

    /** GET /cajas/sucursal/:id — cajas de una sucursal específica */
    @GET("cajas/sucursal/{id}")
    Call<List<Caja>> getCajasPorSucursal(@Path("id") int idSucursal);

    /** POST /cajas — crea una caja nueva */
    @POST("cajas")
    Call<Caja> crearCaja(@Body CajaRequest request);

    /** PUT /cajas/:id — actualiza una caja existente */
    @PUT("cajas/{id}")
    Call<Caja> actualizarCaja(@Path("id") int idCaja, @Body CajaRequest request);

    /** DELETE /cajas/:id — elimina una caja */
    @DELETE("cajas/{id}")
    Call<Void> eliminarCaja(@Path("id") int idCaja);

    // G. Empleados (Admin)

    /** GET /empleados/sucursal/:id — lista empleados de la sucursal */
    @GET("empleados/sucursal/{id}")
    Call<List<Empleado>> getEmpleadosPorSucursal(@Path("id") int idSucursal);

    /** POST /empleados — crea un empleado */
    @POST("empleados")
    Call<Empleado> crearEmpleado(@Body EmpleadoRequest request);

    /** PUT /empleados/:uid — actualiza un empleado */
    @PUT("empleados/{uid}")
    Call<Empleado> actualizarEmpleado(@Path("uid") String uid, @Body EmpleadoRequest request);

    /** DELETE /empleados/:uid — elimina un empleado */
    @DELETE("empleados/{uid}")
    Call<Void> eliminarEmpleado(@Path("uid") String uid);

    // H. Reportes (Admin)

    /** GET /reportes/sucursal/:id_sucursal — consolidado de reportes de una sucursal */
    @GET("reportes/sucursal/{id_sucursal}")
    Call<com.damb.colacero.network.dto.DashboardReporteResponse> getReportesSucursal(@Path("id_sucursal") int idSucursal);
}
