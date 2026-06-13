package mx.uaemex.fi.ingsoft2.pos.crud;

import org.springframework.data.repository.CrudRepository;
import mx.uaemex.fi.ingsoft2.pos.entity.ProductoEntity;
import java.util.Optional;

public interface ProductoCrud extends CrudRepository<ProductoEntity, Long> {
    // Método personalizado para buscar productos rápidamente con el escáner de código de barras
    Optional<ProductoEntity> findByCodigoBarras(String codigoBarras);
}