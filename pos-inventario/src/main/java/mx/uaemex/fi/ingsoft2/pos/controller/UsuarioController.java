package mx.uaemex.fi.ingsoft2.pos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import mx.uaemex.fi.ingsoft2.pos.entity.UsuarioEntity;
import mx.uaemex.fi.ingsoft2.pos.repository.UsuarioRepository;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Endpoint para registrar un usuario
    // URL: POST http://localhost:8081/api/usuarios
    @PostMapping
    public ResponseEntity<UsuarioEntity> crearUsuario(@RequestBody UsuarioEntity usuario) {
        UsuarioEntity nuevoUsuario = usuarioRepository.guardar(usuario);
        return new ResponseEntity<>(nuevoUsuario, HttpStatus.CREATED);
    }

    // Endpoint para listar todos los usuarios con sus roles mapeados
    // URL: GET http://localhost:8081/api/usuarios
    @GetMapping
    public ResponseEntity<Iterable<UsuarioEntity>> listarTodos() {
        return new ResponseEntity<>(usuarioRepository.obtenerTodos(), HttpStatus.OK);
    }
}