package mx.uaemex.fi.ingsoft2.pos.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import mx.uaemex.fi.ingsoft2.pos.crud.TipoUsuarioCrud;
import mx.uaemex.fi.ingsoft2.pos.entity.TipoUsuarioEntity;

import java.util.Optional;

@Repository
public class TipoUsuarioRepository {

    @Autowired
    private TipoUsuarioCrud tipoUsuarioCrud;

    // Guardar o actualizar un tipo de usuario
    public TipoUsuarioEntity guardar(TipoUsuarioEntity tipoUsuario) {
        return tipoUsuarioCrud.save(tipoUsuario);
    }

    // Buscar un rol por su ID
    public Optional<TipoUsuarioEntity> buscarPorId(Long id) {
        return tipoUsuarioCrud.findById(id);
    }

    // Obtener todos los roles configurados
    public Iterable<TipoUsuarioEntity> obtenerTodos() {
        return tipoUsuarioCrud.findAll();
    }

    // Eliminar un rol por ID
    public void eliminar(Long id) {
        tipoUsuarioCrud.deleteById(id);
    }
}