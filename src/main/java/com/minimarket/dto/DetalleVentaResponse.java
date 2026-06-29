package com.minimarket.dto;

import com.minimarket.entity.DetalleVenta;

public record DetalleVentaResponse(Long id, Long ventaId,
                                   Long productoId, String productoNombre,
                                   Integer cantidad, Double precio) {
    public static DetalleVentaResponse from(DetalleVenta d) {
        return new DetalleVentaResponse(
                d.getId(),
                d.getVenta() != null ? d.getVenta().getId() : null,
                d.getProducto() != null ? d.getProducto().getId() : null,
                d.getProducto() != null ? d.getProducto().getNombre() : null,
                d.getCantidad(),
                d.getPrecio()
        );
    }
}
