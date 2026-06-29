package com.minimarket.entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaTest {

    @Test
    void testSetYGetId() {
        Categoria c = new Categoria();
        c.setId(1L);
        assertEquals(1L, c.getId());
    }

    @Test
    void testSetYGetNombre() {
        Categoria c = new Categoria();
        c.setNombre("Lacteos");
        assertEquals("Lacteos", c.getNombre());
    }

    @Test
    void testSetYGetProductos() {
        Categoria c = new Categoria();
        Producto p = new Producto();
        p.setNombre("Leche");
        p.setPrecio(1500.0);
        p.setStock(10);
        c.setProductos(List.of(p));
        assertEquals(1, c.getProductos().size());
        assertEquals("Leche", c.getProductos().get(0).getNombre());
    }

    @Test
    void testCategoriaVacia() {
        Categoria c = new Categoria();
        assertNull(c.getId());
        assertNull(c.getNombre());
        assertNull(c.getProductos());
    }

    @Test
    void testProductosNulos() {
        Categoria c = new Categoria();
        c.setNombre("Bebidas");
        c.setProductos(null);
        assertNull(c.getProductos());
    }
}
