package mx.uaemex.fi.ingsoft2.pos.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import mx.uaemex.fi.ingsoft2.pos.crud.UsuarioCrud;
import mx.uaemex.fi.ingsoft2.pos.entity.UsuarioEntity;

import java.util.Optional;

@Repository
public class UsuarioRepository {

    @Autowired
    private UsuarioCrud usuarioCrud;

    // Guardar o actualizar un usuario (cajero/administrador)
    public UsuarioEntity guardar(UsuarioEntity usuario) {
        return usuarioCrud.save(usuario);
    }

    // Buscar un usuario por su ID
    public Optional<UsuarioEntity> buscarPorId(Long id) {
        return usuarioCrud.findById(id);
    }

    // Buscar un usuario por su nombre de usuario (para inicio de sesión)
    public Optional<UsuarioEntity> buscarPorUsername(String username) {
        return usuarioCrud.findByUsername(username);
    }

    // Obtener la lista completa de usuarios
    public Iterable<UsuarioEntity> obtenerTodos() {
        return usuarioCrud.findAll();
    }
}