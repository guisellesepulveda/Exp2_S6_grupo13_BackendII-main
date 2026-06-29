package com.minimarket.dto;

import com.minimarket.entity.Categoria;

public record CategoriaResponse(Long id, String nombre) {
    public static CategoriaResponse from(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre());
    }
}
