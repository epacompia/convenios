package org.canalesCMAC.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "recaudacion_codigo_respuesta", indexes = {
    @Index(name = "idx_codigo_respuesta_familia", columnList = "familia,activo")
})
public class CodigoRespuestaCatalogo extends EntidadBase {

    @Column(nullable = false, unique = true, length = 2)
    public String codigo;

    @Column(nullable = false, length = 40)
    public String estado;

    @Column(nullable = false, length = 500)
    public String descripcion;

    @Column(nullable = false, length = 40)
    public String familia;

    @Column(name = "http_status", nullable = false)
    public int httpStatus;

    @Column(nullable = false)
    public boolean exitoso;

    @Column(nullable = false)
    public boolean reintentable;

    @Column(name = "requiere_conciliacion", nullable = false)
    public boolean requiereConciliacion;

    @Column(nullable = false)
    public boolean activo = true;

    @Column(nullable = false)
    public int orden;
}
