package com.minimarket.dto;

import com.minimarket.entity.Producto;

public record ProductoResponse(Long id, String nombre, Double precio, Integer stock,
                               Long categoriaId, String categoriaNombre) {
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getPrecio(),
                p.getStock(),
                p.getCategoria() != null ? p.getCategoria().getId() : null,
                p.getCategoria() != null ? p.getCategoria().getNombre() : null
        );
    }
}
