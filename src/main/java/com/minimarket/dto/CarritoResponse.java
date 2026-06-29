package com.minimarket.dto;

import com.minimarket.entity.Carrito;

public record CarritoResponse(Long id, Long usuarioId, String usuarioUsername,
                              Long productoId, String productoNombre, Integer cantidad) {
    public static CarritoResponse from(Carrito c) {
        return new CarritoResponse(
                c.getId(),
                c.getUsuario() != null ? c.getUsuario().getId() : null,
                c.getUsuario() != null ? c.getUsuario().getUsername() : null,
                c.getProducto() != null ? c.getProducto().getId() : null,
                c.getProducto() != null ? c.getProducto().getNombre() : null,
                c.getCantidad()
        );
    }
}
