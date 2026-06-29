package com.minimarket.dto;

import com.minimarket.entity.Venta;

import java.util.Date;

public record VentaResponse(Long id, Long usuarioId, String usuarioUsername, Date fecha) {
    public static VentaResponse from(Venta v) {
        return new VentaResponse(
                v.getId(),
                v.getUsuario() != null ? v.getUsuario().getId() : null,
                v.getUsuario() != null ? v.getUsuario().getUsername() : null,
                v.getFecha()
        );
    }
}
