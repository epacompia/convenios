package org.canalesCMAC.application;

/**
 * Definición de un código normalizado de respuesta, cargada desde la tabla
 * {@code recaudacion_codigo_respuesta} y opcionalmente sobrescrita por configuración.
 */
public record CodigoRespuesta(
    String codigo,
    String estado,
    String descripcion,
    String familia,
    int httpStatus,
    boolean exitoso,
    boolean reintentable,
    boolean requiereConciliacion) {

    public static final String FAMILIA_EXITO = "EXITO";
    public static final String FAMILIA_SIN_REGISTROS = "SIN_REGISTROS";
    public static final String FAMILIA_INTERMEDIO = "INTERMEDIO";
    public static final String FAMILIA_RECHAZO = "RECHAZO";
    public static final String FAMILIA_ERROR_TECNICO = "ERROR_TECNICO";

    public boolean esExitoso() {
        return exitoso;
    }

    public boolean esRechazo() {
        return FAMILIA_RECHAZO.equals(familia);
    }

    public boolean esTecnico() {
        return FAMILIA_ERROR_TECNICO.equals(familia);
    }
}
