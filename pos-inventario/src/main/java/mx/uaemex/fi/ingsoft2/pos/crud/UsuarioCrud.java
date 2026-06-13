package mx.uaemex.fi.ingsoft2.pos.crud;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import mx.uaemex.fi.ingsoft2.pos.entity.UsuarioEntity;

public interface UsuarioCrud extends CrudRepository<UsuarioEntity, Long> {
    
    // Spring Boot generará automáticamente el SQL para buscar por username
    Optional<UsuarioEntity> findByUsername(String username);
}