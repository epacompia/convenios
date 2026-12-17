package org.canalesCMAC.domain.exception;

public class ProveedorException extends RuntimeException {

    public static final int BAD_GATEWAY = 502;
    public static final int SERVICE_UNAVAILABLE = 503;
    public static final int GATEWAY_TIMEOUT = 504;
    public static final int TOO_MANY_REQUESTS = 429;

    private final int status;
    private final boolean reintentable;
    private final String codigo;

    public ProveedorException(String mensaje, int status, boolean reintentable, Throwable causa) {
        this(mensaje, status, reintentable, causa, null);
    }

    public ProveedorException(String mensaje, int status, boolean reintentable,
                              Throwable causa, String codigo) {
        super(mensaje, causa);
        this.status = status;
        this.reintentable = reintentable;
        this.codigo = codigo;
    }

    public int status() {
        return status;
    }

    public boolean reintentable() {
        return reintentable;
    }

    /**
     * Código normalizado del catálogo (20, 22, 30, 31, 32...). Puede ser null
     * cuando la excepción se construye sin clasificación explícita.
     */
    public String codigo() {
        return codigo;
    }
}
