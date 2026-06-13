package mx.uaemex.fi.ingsoft2.pos.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import mx.uaemex.fi.ingsoft2.pos.crud.ProductoCrud;
import mx.uaemex.fi.ingsoft2.pos.entity.ProductoEntity;

import java.util.Optional;

@Repository
public class ProductoRepository {

    @Autowired
    private ProductoCrud productoCrud;

    public ProductoEntity guardar(ProductoEntity producto) {
        return productoCrud.save(producto);
    }

    public Optional<ProductoEntity> buscarPorId(Long id) {
        return productoCrud.findById(id);
    }

    public Optional<ProductoEntity> buscarPorCodigoBarras(String codigoBarras) {
        return productoCrud.findByCodigoBarras(codigoBarras);
    }

    public Iterable<ProductoEntity> obtenerTodos() {
        return productoCrud.findAll();
    }

    public void eliminar(Long id) {
        productoCrud.deleteById(id);
    }
}