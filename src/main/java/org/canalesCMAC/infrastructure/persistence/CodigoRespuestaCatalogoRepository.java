package org.canalesCMAC.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CodigoRespuestaCatalogoRepository
    implements PanacheRepositoryBase<CodigoRespuestaCatalogo, Long> {

    public Optional<CodigoRespuestaCatalogo> porCodigo(String codigo) {
        return find("codigo", codigo).firstResultOptional();
    }

    public List<CodigoRespuestaCatalogo> activos() {
        return list("activo = true order by orden");
    }
}
