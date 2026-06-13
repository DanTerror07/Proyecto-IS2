package mx.uaemex.fi.ingsoft2.pos.crud;

import org.springframework.data.repository.CrudRepository;
import mx.uaemex.fi.ingsoft2.pos.entity.DetalleVentaEntity;

public interface DetalleVentaCrud extends CrudRepository<DetalleVentaEntity, Long> {
}