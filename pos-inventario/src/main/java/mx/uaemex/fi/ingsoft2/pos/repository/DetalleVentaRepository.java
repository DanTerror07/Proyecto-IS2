package mx.uaemex.fi.ingsoft2.pos.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import mx.uaemex.fi.ingsoft2.pos.crud.DetalleVentaCrud;
import mx.uaemex.fi.ingsoft2.pos.entity.DetalleVentaEntity;

import java.util.Optional;

@Repository
public class DetalleVentaRepository {

    @Autowired
    private DetalleVentaCrud detalleVentaCrud;

    public DetalleVentaEntity guardar(DetalleVentaEntity detalle) {
        return detalleVentaCrud.save(detalle);
    }

    public Optional<DetalleVentaEntity> buscarPorId(Long id) {
        return detalleVentaCrud.findById(id);
    }

    public Iterable<DetalleVentaEntity> obtenerTodos() {
        return detalleVentaCrud.findAll();
    }
}