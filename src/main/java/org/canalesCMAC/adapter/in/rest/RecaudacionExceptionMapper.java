package org.canalesCMAC.adapter.in.rest;

import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.canalesCMAC.domain.exception.RecaudacionException;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class RecaudacionExceptionMapper implements ExceptionMapper<RecaudacionException> {

    private static final Logger LOG = Logger.getLogger(RecaudacionExceptionMapper.class);

    @Inject
    SolicitudContexto contexto;

    @Inject
    CatalogoCodigosRespuesta catalogo;

    @Override
    public Response toResponse(RecaudacionException excepcion) {
        LOG.warnf("solicitud rechazada mensaje=%s", excepcion.getMessage());
        return RespuestaError.construir(contexto, catalogo, "20", excepcion.getMessage());
    }
}
