package com.damb.colacero.util;

/**
 * Wrapper genérico que encapsula el estado de una operación asíncrona.
 * Toda la capa UI observa LiveData<Resource<T>> en lugar de manejar
 * estado manualmente.
 *
 * Uso:
 *   viewModel.resultado.observe(this, resource -> {
 *       switch (resource.status) {
 *           case LOADING: ...
 *           case SUCCESS: resource.data ...
 *           case ERROR:   resource.message ...
 *       }
 *   });
 */
public class Resource<T> {

    public enum Status { LOADING, SUCCESS, ERROR }

    public final Status status;
    public final T      data;
    public final String message;

    private Resource(Status status, T data, String message) {
        this.status  = status;
        this.data    = data;
        this.message = message;
    }

    // ─── Factory methods ──────────────────────────────────────────────────────

    public static <T> Resource<T> loading() {
        return new Resource<>(Status.LOADING, null, null);
    }

    public static <T> Resource<T> success(T data) {
        return new Resource<>(Status.SUCCESS, data, null);
    }

    public static <T> Resource<T> error(String message) {
        return new Resource<>(Status.ERROR, null, message);
    }

    public static <T> Resource<T> error(String message, T data) {
        return new Resource<>(Status.ERROR, data, message);
    }

    // ─── Helpers de consulta ──────────────────────────────────────────────────

    public boolean isLoading() { return status == Status.LOADING; }
    public boolean isSuccess() { return status == Status.SUCCESS; }
    public boolean isError()   { return status == Status.ERROR; }
}
