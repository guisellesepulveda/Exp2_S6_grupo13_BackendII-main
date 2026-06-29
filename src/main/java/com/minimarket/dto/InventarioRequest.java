package com.minimarket.dto;

import java.util.Date;

public record InventarioRequest(Long productoId, Integer cantidad, String tipoMovimiento, Date fechaMovimiento) {}
