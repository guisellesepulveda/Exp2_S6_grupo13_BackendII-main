package com.minimarket.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarritoTest {

    @Test
    void testSetYGetId() {
        Carrito c = new Carrito();
        c.setId(1L);
        assertEquals(1L, c.getId());
    }

    @Test
    void testSetYGetCantidad() {
        Carrito c = new Carrito();
        c.setCantidad(5);
        assertEquals(5, c.getCantidad());
    }

    @Test
    void testSetYGetUsuario() {
        Carrito c = new Carrito();
        Usuario u = new Usuario();
        u.setUsername("admin");
        c.setUsuario(u);
        assertNotNull(c.getUsuario());
        assertEquals("admin", c.getUsuario().getUsername());
    }

    @Test
    void testSetYGetProducto() {
        Carrito c = new Carrito();
        Producto p = new Producto();
        p.setNombre("Arroz");
        p.setPrecio(2000.0);
        p.setStock(50);
        c.setProducto(p);
        assertNotNull(c.getProducto());
        assertEquals("Arroz", c.getProducto().getNombre());
    }

    @Test
    void testCarritoVacio() {
        Carrito c = new Carrito();
        assertNull(c.getId());
        assertNull(c.getCantidad());
        assertNull(c.getUsuario());
        assertNull(c.getProducto());
    }

    @Test
    void testCantidadCero() {
        Carrito c = new Carrito();
        c.setCantidad(0);
        assertEquals(0, c.getCantidad());
    }

    // === Pruebas S5: Disponibilidad de stock ===

    @Test
    void testAgregarProductoConStockSuficiente() {
        Producto p = new Producto();
        p.setNombre("Arroz");
        p.setStock(10);

        Carrito c = new Carrito();
        boolean resultado = c.agregarProducto(p, 5);

        assertTrue(resultado);
        assertEquals(p, c.getProducto());
        assertEquals(5, c.getCantidad());
    }

    @Test
    void testAgregarProductoSinStockSuficiente() {
        Producto p = new Producto();
        p.setNombre("Arroz");
        p.setStock(3);

        Carrito c = new Carrito();
        boolean resultado = c.agregarProducto(p, 5);

        assertFalse(resultado);
        assertNull(c.getProducto());
        assertNull(c.getCantidad());
    }

    @Test
    void testAgregarProductoConStockExacto() {
        Producto p = new Producto();
        p.setNombre("Azucar");
        p.setStock(5);

        Carrito c = new Carrito();
        boolean resultado = c.agregarProducto(p, 5);

        assertTrue(resultado);
        assertEquals(5, c.getCantidad());
    }

    // === Prueba S5: Validación relación Producto-Usuario ===

    @Test
    void testUsuarioAsociadoAlCarritoEsCorrecto() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("juan");

        Carrito c = new Carrito();
        c.setUsuario(u);

        assertNotNull(c.getUsuario());
        assertEquals(1L, c.getUsuario().getId());
        assertEquals("juan", c.getUsuario().getUsername());
    }
}
