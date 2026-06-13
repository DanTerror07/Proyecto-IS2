package mx.uaemex.fi.ingsoft2.pos.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mx.uaemex.fi.ingsoft2.pos.entity.*;
import mx.uaemex.fi.ingsoft2.pos.repository.*;
import mx.uaemex.fi.ingsoft2.pos.service.dto.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional // Si algo falla (ej. sin stock), se cancela todo en la BD automáticamente
    public VentaEntity procesarVenta(OrdenVentaDTO orden) {
        
        // 1. Validar que exista el usuario/cajero
        UsuarioEntity usuario = usuarioRepository.buscarPorId(orden.getIdUsuario())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + orden.getIdUsuario()));

        // 2. Crear el cascarón de la venta
        VentaEntity venta = new VentaEntity();
        venta.setUsuario(usuario);
        venta.setFecha(LocalDateTime.now());
        venta.setTotal(0.0); // Lo calcularemos en el ciclo
        
        // Guardar inicialmente para generar el ID de la venta
        venta = ventaRepository.guardar(venta);

        Double totalVenta = 0.0;
        List<DetalleVentaEntity> detalles = new ArrayList<>();

        // 3. Procesar cada artículo del carrito
        for (CarritoItemDTO item : orden.getItems()) {
            ProductoEntity producto = productoRepository.buscarPorId(item.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + item.getIdProducto()));

            // Regla de Negocio: Validar Stock
            if (producto.getStock() < item.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getDescripcion() + ". Disponibles: " + producto.getStock());
            }

            // Restar del inventario y actualizar en la BD
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.guardar(producto);

            // Calcular subtotal de este producto
            Double subtotal = producto.getPrecio() * item.getCantidad();
            totalVenta += subtotal;

            // Crear el renglón del detalle
            DetalleVentaEntity detalle = new DetalleVentaEntity();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            
            detalles.add(detalle);
        }

        // 4. Actualizar el total definitivo de la venta
        venta.setTotal(totalVenta);
        ventaRepository.guardar(venta);

        // 5. Guardar todos los renglones del ticket
        for (DetalleVentaEntity d : detalles) {
            detalleVentaRepository.guardar(d);
        }

        return venta;
    }
}