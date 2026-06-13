package mx.uaemex.fi.ingsoft2.pos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import mx.uaemex.fi.ingsoft2.pos.entity.VentaEntity;
import mx.uaemex.fi.ingsoft2.pos.service.VentaService;
import mx.uaemex.fi.ingsoft2.pos.service.dto.OrdenVentaDTO;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    // Ahora recibe la Orden Completa (Cajero + Lista de compras)
    // POST http://localhost:8081/api/ventas
    @PostMapping
    public ResponseEntity<?> crearVenta(@RequestBody OrdenVentaDTO orden) {
        try {
            VentaEntity nuevaVenta = ventaService.procesarVenta(orden);
            return new ResponseEntity<>(nuevaVenta, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            // Si truena por falta de stock o usuario inválido, mandamos el mensaje de error
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}