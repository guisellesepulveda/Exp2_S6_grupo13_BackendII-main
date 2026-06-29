package com.minimarket.dto;

public record DetalleVentaRequest(Long ventaId, Long productoId, Integer cantidad, Double precio) {}
