package com.minimarket.dto;

public record ProductoRequest(String nombre, Double precio, Integer stock, Long categoriaId) {}
