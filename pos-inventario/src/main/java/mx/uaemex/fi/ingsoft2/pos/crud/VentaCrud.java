package mx.uaemex.fi.ingsoft2.pos.crud;

import org.springframework.data.repository.CrudRepository;
import mx.uaemex.fi.ingsoft2.pos.entity.VentaEntity;

public interface VentaCrud extends CrudRepository<VentaEntity, Long> {
}