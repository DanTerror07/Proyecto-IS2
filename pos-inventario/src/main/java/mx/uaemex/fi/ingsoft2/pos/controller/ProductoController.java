package mx.uaemex.fi.ingsoft2.pos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import mx.uaemex.fi.ingsoft2.pos.entity.ProductoEntity;
import mx.uaemex.fi.ingsoft2.pos.repository.ProductoRepository;

import java.util.Optional;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;

    // Registrar un producto nuevo
    // POST http://localhost:8081/api/productos
    @PostMapping
    public ResponseEntity<ProductoEntity> crearProducto(@RequestBody ProductoEntity producto) {
        ProductoEntity nuevoProducto = productoRepository.guardar(producto);
        return new ResponseEntity<>(nuevoProducto, HttpStatus.CREATED);
    }

    // Listar todo el inventario
    // GET http://localhost:8081/api/productos
    @GetMapping
    public ResponseEntity<Iterable<ProductoEntity>> listarTodos() {
        return new ResponseEntity<>(productoRepository.obtenerTodos(), HttpStatus.OK);
    }

    // Buscar un producto específico por su código de barras (útil para la caja)
    // GET http://localhost:8081/api/productos/codigo/{codigo}
    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<ProductoEntity> buscarPorCodigo(@PathVariable String codigo) {
        Optional<ProductoEntity> producto = productoRepository.buscarPorCodigoBarras(codigo);
        return producto.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}