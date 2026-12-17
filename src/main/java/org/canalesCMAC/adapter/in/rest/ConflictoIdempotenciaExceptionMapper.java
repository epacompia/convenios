package org.canalesCMAC.adapter.in.rest;

import org.canalesCMAC.application.CatalogoCodigosRespuesta;
import org.canalesCMAC.domain.exception.ConflictoIdempotenciaException;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ConflictoIdempotenciaExceptionMapper
    implements ExceptionMapper<ConflictoIdempotenciaException> {

    private static final Logger LOG =
        Logger.getLogger(ConflictoIdempotenciaExceptionMapper.class);

    @Inject
    SolicitudContexto contexto;

    @Inject
    CatalogoCodigosRespuesta catalogo;

    @Override
    public Response toResponse(ConflictoIdempotenciaException excepcion) {
        LOG.warnf("conflicto de idempotencia mensaje=%s", excepcion.getMessage());
        return RespuestaError.construir(contexto, catalogo, "20", excepcion.getMessage());
    }
}
