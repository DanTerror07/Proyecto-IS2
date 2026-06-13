package mx.uaemex.fi.ingsoft2.pos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import mx.uaemex.fi.ingsoft2.pos.entity.TipoUsuarioEntity;
import mx.uaemex.fi.ingsoft2.pos.repository.TipoUsuarioRepository;

@RestController
@RequestMapping("/api/tipos-usuario")
public class TipoUsuarioController {

    @Autowired
    private TipoUsuarioRepository tipoUsuarioRepository;

    // Endpoint para registrar un nuevo rol (Ej. Administrador, Cajero)
    // URL: POST http://localhost:8081/api/tipos-usuario
    @PostMapping
    public ResponseEntity<TipoUsuarioEntity> crearTipoUsuario(@RequestBody TipoUsuarioEntity tipoUsuario) {
        TipoUsuarioEntity nuevoTipo = tipoUsuarioRepository.guardar(tipoUsuario);
        return new ResponseEntity<>(nuevoTipo, HttpStatus.CREATED);
    }

    // Endpoint para listar todos los roles existentes
    // URL: GET http://localhost:8081/api/tipos-usuario
    @GetMapping
    public ResponseEntity<Iterable<TipoUsuarioEntity>> listarTodos() {
        return new ResponseEntity<>(tipoUsuarioRepository.obtenerTodos(), HttpStatus.OK);
    }
}