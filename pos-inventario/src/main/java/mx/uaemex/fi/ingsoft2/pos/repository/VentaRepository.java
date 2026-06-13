package mx.uaemex.fi.ingsoft2.pos.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import mx.uaemex.fi.ingsoft2.pos.crud.VentaCrud;
import mx.uaemex.fi.ingsoft2.pos.entity.VentaEntity;

import java.util.Optional;

@Repository
public class VentaRepository {

    @Autowired
    private VentaCrud ventaCrud;

    public VentaEntity guardar(VentaEntity venta) {
        return ventaCrud.save(venta);
    }

    public Optional<VentaEntity> buscarPorId(Long id) {
        return ventaCrud.findById(id);
    }

    public Iterable<VentaEntity> obtenerTodos() {
        return ventaCrud.findAll();
    }
}