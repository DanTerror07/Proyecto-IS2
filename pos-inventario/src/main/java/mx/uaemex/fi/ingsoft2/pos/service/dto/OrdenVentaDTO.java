package mx.uaemex.fi.ingsoft2.pos.service.dto;

import java.util.List;

public class OrdenVentaDTO {
    private Long idUsuario; // El cajero que vende
    private List<CarritoItemDTO> items;

    public OrdenVentaDTO() {}

    // Getters y Setters
    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public List<CarritoItemDTO> getItems() { return items; }
    public void setItems(List<CarritoItemDTO> items) { this.items = items; }
}