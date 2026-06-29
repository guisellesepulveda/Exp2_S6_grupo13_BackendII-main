package com.minimarket.entity;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class InventarioTest {

    @Test
    void testSetYGetId() {
        Inventario inv = new Inventario();
        inv.setId(1L);
        assertEquals(1L, inv.getId());
    }

    @Test
    void testSetYGetCantidad() {
        Inventario inv = new Inventario();
        inv.setCantidad(100);
        assertEquals(100, inv.getCantidad());
    }

    @Test
    void testSetYGetTipoMovimiento() {
        Inventario inv = new Inventario();
        inv.setTipoMovimiento("Entrada");
        assertEquals("Entrada", inv.getTipoMovimiento());
    }

    @Test
    void testTipoMovimientoSalida() {
        Inventario inv = new Inventario();
        inv.setTipoMovimiento("Salida");
        assertEquals("Salida", inv.getTipoMovimiento());
    }

    @Test
    void testSetYGetFechaMovimiento() {
        Inventario inv = new Inventario();
        Date fecha = new Date();
        inv.setFechaMovimiento(fecha);
        assertEquals(fecha, inv.getFechaMovimiento());
    }

    @Test
    void testSetYGetProducto() {
        Inventario inv = new Inventario();
        Producto p = new Producto();
        p.setNombre("Leche");
        p.setPrecio(1500.0);
        p.setStock(20);
        inv.setProducto(p);
        assertNotNull(inv.getProducto());
        assertEquals("Leche", inv.getProducto().getNombre());
    }

    @Test
    void testInventarioVacio() {
        Inventario inv = new Inventario();
        assertNull(inv.getId());
        assertNull(inv.getCantidad());
        assertNull(inv.getTipoMovimiento());
        assertNull(inv.getFechaMovimiento());
        assertNull(inv.getProducto());
    }

    // === Pruebas S5: Información de Movimiento ===

    @Test
    void testCamposMovimientoNoSonNulosNiVacios() {
        Inventario inv = new Inventario();
        inv.setTipoMovimiento("Entrada");
        inv.setCantidad(50);

        assertNotNull(inv.getTipoMovimiento());
        assertFalse(inv.getTipoMovimiento().isEmpty());
        assertNotNull(inv.getCantidad());
        assertTrue(inv.getCantidad() > 0);
    }

    @Test
    void testTipoMovimientoNoEsVacio() {
        Inventario inv = new Inventario();
        inv.setTipoMovimiento("Salida");

        assertFalse(inv.getTipoMovimiento().isEmpty());
        assertNotEquals("", inv.getTipoMovimiento());
    }

    // === Prueba S5: Relación Producto-Inventario ===

    @Test
    void testProductoAsociadoAlInventarioEsCorrecto() {
        Producto p = new Producto();
        p.setId(10L);
        p.setNombre("Leche");
        p.setPrecio(1500.0);
        p.setStock(100);

        Inventario inv = new Inventario();
        inv.setProducto(p);

        assertNotNull(inv.getProducto());
        assertEquals(10L, inv.getProducto().getId());
        assertEquals("Leche", inv.getProducto().getNombre());
        assertEquals(100, inv.getProducto().getStock());
    }
}
