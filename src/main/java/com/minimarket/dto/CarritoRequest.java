package com.minimarket.dto;

public record CarritoRequest(Long usuarioId, Long productoId, Integer cantidad) {}
