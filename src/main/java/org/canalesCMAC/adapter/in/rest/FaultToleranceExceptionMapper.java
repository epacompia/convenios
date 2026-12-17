package org.canalesCMAC.adapter.in.rest;

import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.faulttolerance.exceptions.FaultToleranceException;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class FaultToleranceExceptionMapper
    implements ExceptionMapper<FaultToleranceException> {

    private static final Logger LOG =
        Logger.getLogger(FaultToleranceExceptionMapper.class);

    @Inject
    SolicitudContexto contexto;

    @Inject
    CatalogoCodigosRespuesta catalogo;

    @Override
    public Response toResponse(FaultToleranceException excepcion) {
        String codigo = excepcion instanceof TimeoutException
            || excepcion instanceof CircuitBreakerOpenException ? "30" : "31";
        LOG.errorf("fallo de resiliencia codigo=%s mensaje=%s", codigo, excepcion.getMessage());
        return RespuestaError.construir(contexto, catalogo, codigo, excepcion.getMessage());
    }
}
