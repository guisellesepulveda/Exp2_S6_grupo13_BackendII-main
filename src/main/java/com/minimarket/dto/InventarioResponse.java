package com.minimarket.dto;

import com.minimarket.entity.Inventario;

import java.util.Date;

public record InventarioResponse(Long id, Long productoId, String productoNombre,
                                 Integer cantidad, String tipoMovimiento, Date fechaMovimiento) {
    public static InventarioResponse from(Inventario i) {
        return new InventarioResponse(
                i.getId(),
                i.getProducto() != null ? i.getProducto().getId() : null,
                i.getProducto() != null ? i.getProducto().getNombre() : null,
                i.getCantidad(),
                i.getTipoMovimiento(),
                i.getFechaMovimiento()
        );
    }
}
