package com.minimarket;

import com.minimarket.entity.*;
import com.minimarket.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VentaTest {

    @Mock
    private ProductoRepository productoRepository;

    @Test
    public void testValidacionStockSuficiente() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Arroz 1kg");
        producto.setPrecio(2500.0);
        producto.setStock(50);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        Optional<Producto> resultado = productoRepository.findById(1L);
        assertTrue(resultado.isPresent());

        int cantidadSolicitada = 10;
        assertTrue(resultado.get().getStock() >= cantidadSolicitada);

        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    public void testValidacionStockInsuficiente() {
        Producto producto = new Producto();
        producto.setId(2L);
        producto.setNombre("Aceite 1L");
        producto.setPrecio(3200.0);
        producto.setStock(3);

        when(productoRepository.findById(2L)).thenReturn(Optional.of(producto));

        Optional<Producto> resultado = productoRepository.findById(2L);
        assertTrue(resultado.isPresent());

        int cantidadSolicitada = 10;
        assertFalse(resultado.get().getStock() >= cantidadSolicitada);
    }

    @Test
    public void testCalculoTotalVenta() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cajero1");

        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setFecha(new Date());

        Producto p1 = new Producto();
        p1.setPrecio(2500.0);

        Producto p2 = new Producto();
        p2.setPrecio(1800.0);

        DetalleVenta d1 = new DetalleVenta();
        d1.setProducto(p1);
        d1.setCantidad(2);
        d1.setPrecio(p1.getPrecio());

        DetalleVenta d2 = new DetalleVenta();
        d2.setProducto(p2);
        d2.setCantidad(3);
        d2.setPrecio(p2.getPrecio());

        venta.setDetalles(List.of(d1, d2));

        // (2500 * 2) + (1800 * 3) = 5000 + 5400 = 10400
        double totalCalculado = venta.getDetalles().stream()
                .mapToDouble(d -> d.getPrecio() * d.getCantidad())
                .sum();

        assertEquals(10400.0, totalCalculado, 0.01);
    }

    @Test
    public void testAccesoSegunRolAdmin() {
        Rol rolAdmin = new Rol("ADMIN");
        Usuario usuarioAdmin = new Usuario();
        usuarioAdmin.setUsername("admin");
        usuarioAdmin.setRoles(Set.of(rolAdmin));

        boolean tieneAcceso = usuarioAdmin.getRoles().stream()
                .anyMatch(r -> r.getNombre().equals("ADMIN"));

        assertTrue(tieneAcceso);
    }

    @Test
    public void testAccesoSegunRolUserNoPermitido() {
        Usuario usuarioBasico = new Usuario();
        usuarioBasico.setUsername("cliente");
        usuarioBasico.setRoles(Set.of(new Rol("USER")));

        boolean tieneAcceso = usuarioBasico.getRoles().stream()
                .anyMatch(r -> r.getNombre().equals("ADMIN"));

        assertFalse(tieneAcceso);
    }
}
