package org.canalesCMAC.adapter.in.rest;

import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ValidacionExceptionMapper implements ExceptionMapper<IllegalArgumentException> {

    private static final Logger LOG = Logger.getLogger(ValidacionExceptionMapper.class);

    @Inject
    SolicitudContexto contexto;

    @Inject
    CatalogoCodigosRespuesta catalogo;

    @Override
    public Response toResponse(IllegalArgumentException excepcion) {
        LOG.debugf("solicitud inválida mensaje=%s", excepcion.getMessage());
        return RespuestaError.construir(contexto, catalogo, "20", excepcion.getMessage());
    }
}
