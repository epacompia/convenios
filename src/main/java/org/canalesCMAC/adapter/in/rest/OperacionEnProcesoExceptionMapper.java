package org.canalesCMAC.adapter.in.rest;

import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.canalesCMAC.domain.exception.OperacionEnProcesoException;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class OperacionEnProcesoExceptionMapper
    implements ExceptionMapper<OperacionEnProcesoException> {

    private static final Logger LOG =
        Logger.getLogger(OperacionEnProcesoExceptionMapper.class);

    @Inject
    SolicitudContexto contexto;

    @Inject
    CatalogoCodigosRespuesta catalogo;

    @Override
    public Response toResponse(OperacionEnProcesoException excepcion) {
        LOG.warnf("operacion en proceso mensaje=%s", excepcion.getMessage());
        return RespuestaError.construir(contexto, catalogo, "11", excepcion.getMessage());
    }
}
