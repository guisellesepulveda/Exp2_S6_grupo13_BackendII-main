package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.DetalleVentaService;
import com.minimarket.service.ProductoService;
import com.minimarket.service.VentaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DetalleVentaController.class)
@Import(SecurityConfig.class)
class DetalleVentaControllerTest {

    @MockBean
    private DetalleVentaService detalleVentaService;

    @MockBean
    private VentaService ventaService;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void listar_devuelve200() throws Exception {
        DetalleVenta d = new DetalleVenta();
        d.setCantidad(2);
        d.setPrecio(3000.0);
        when(detalleVentaService.findAll()).thenReturn(List.of(d));

        mockMvc.perform(get("/api/detalle-ventas"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_existente_devuelve200() throws Exception {
        DetalleVenta d = new DetalleVenta();
        d.setCantidad(5);
        d.setPrecio(1500.0);
        when(detalleVentaService.findById(1L)).thenReturn(Optional.of(d));

        mockMvc.perform(get("/api/detalle-ventas/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_noExistente_devuelve404() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/detalle-ventas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardar_devuelve200() throws Exception {
        Venta venta = new Venta();
        venta.setId(1L);
        Producto producto = new Producto();
        producto.setId(1L);
        DetalleVenta d = new DetalleVenta();
        d.setVenta(venta);
        d.setProducto(producto);
        d.setCantidad(2);
        d.setPrecio(1500.0);

        when(ventaService.findById(1L)).thenReturn(Optional.of(venta));
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));
        when(detalleVentaService.save(any())).thenReturn(d);

        mockMvc.perform(post("/api/detalle-ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ventaId\":1,\"productoId\":1,\"cantidad\":2,\"precio\":1500.0}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizar_existente_devuelve200() throws Exception {
        Venta venta = new Venta();
        venta.setId(1L);
        Producto producto = new Producto();
        producto.setId(1L);
        DetalleVenta existente = new DetalleVenta();
        existente.setCantidad(1);
        existente.setPrecio(1000.0);
        DetalleVenta actualizado = new DetalleVenta();
        actualizado.setVenta(venta);
        actualizado.setProducto(producto);
        actualizado.setCantidad(3);
        actualizado.setPrecio(1800.0);

        when(detalleVentaService.findById(1L)).thenReturn(Optional.of(existente));
        when(ventaService.findById(1L)).thenReturn(Optional.of(venta));
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));
        when(detalleVentaService.save(any())).thenReturn(actualizado);

        mockMvc.perform(put("/api/detalle-ventas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ventaId\":1,\"productoId\":1,\"cantidad\":3,\"precio\":1800.0}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizar_noExistente_devuelve404() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/detalle-ventas/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ventaId\":1,\"productoId\":1,\"cantidad\":1,\"precio\":500.0}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminar_existente_devuelve204() throws Exception {
        DetalleVenta d = new DetalleVenta();
        d.setCantidad(2);
        d.setPrecio(1000.0);
        when(detalleVentaService.findById(1L)).thenReturn(Optional.of(d));

        mockMvc.perform(delete("/api/detalle-ventas/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminar_noExistente_devuelve404() throws Exception {
        when(detalleVentaService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/detalle-ventas/99"))
                .andExpect(status().isNotFound());
    }
}
