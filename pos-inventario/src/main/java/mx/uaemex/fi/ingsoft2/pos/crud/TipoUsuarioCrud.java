package mx.uaemex.fi.ingsoft2.pos.crud;

import org.springframework.data.repository.CrudRepository;
import mx.uaemex.fi.ingsoft2.pos.entity.TipoUsuarioEntity;

public interface TipoUsuarioCrud extends CrudRepository<TipoUsuarioEntity, Long> {
    // Al extender de CrudRepository ya tenemos automáticamente: save(), findById(), delete(), etc.
}