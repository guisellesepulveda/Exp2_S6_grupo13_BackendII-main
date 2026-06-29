package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.InventarioService;
import com.minimarket.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventarioController.class)
@Import(SecurityConfig.class)
class InventarioControllerTest {

    @MockBean
    private InventarioService inventarioService;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    private Producto buildProducto() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Categoria Test");

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Producto Test");
        producto.setPrecio(10.0);
        producto.setStock(100);
        producto.setCategoria(categoria);
        return producto;
    }

    private Inventario buildInventario(Producto producto, int cantidad, String tipoMovimiento) {
        Inventario inv = new Inventario();
        inv.setProducto(producto);
        inv.setCantidad(cantidad);
        inv.setTipoMovimiento(tipoMovimiento);
        inv.setFechaMovimiento(new Date());
        return inv;
    }

    @Test
    @WithMockUser
    void listar_devuelve200() throws Exception {
        Producto producto = buildProducto();
        Inventario inv = buildInventario(producto, 100, "Entrada");
        when(inventarioService.findAll()).thenReturn(List.of(inv));

        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_existente_devuelve200() throws Exception {
        Producto producto = buildProducto();
        Inventario inv = buildInventario(producto, 50, "Salida");
        when(inventarioService.findById(1L)).thenReturn(Optional.of(inv));

        mockMvc.perform(get("/api/inventario/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_noExistente_devuelve404() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/inventario/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    void guardar_devuelve200() throws Exception {
        Producto producto = buildProducto();
        Inventario inv = buildInventario(producto, 30, "Entrada");
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));
        when(inventarioService.save(any())).thenReturn(inv);

        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\":1,\"cantidad\":30,\"tipoMovimiento\":\"Entrada\",\"fechaMovimiento\":1735689600000}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    void actualizar_existente_devuelve200() throws Exception {
        Producto producto = buildProducto();
        Inventario existente = buildInventario(producto, 10, "Entrada");
        Inventario actualizado = buildInventario(producto, 20, "Salida");
        when(inventarioService.findById(1L)).thenReturn(Optional.of(existente));
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));
        when(inventarioService.save(any())).thenReturn(actualizado);

        mockMvc.perform(put("/api/inventario/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\":1,\"cantidad\":20,\"tipoMovimiento\":\"Salida\",\"fechaMovimiento\":1735689600000}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    void actualizar_noExistente_devuelve404() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/inventario/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\":1,\"cantidad\":5,\"tipoMovimiento\":\"Entrada\",\"fechaMovimiento\":1735689600000}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    void eliminar_existente_devuelve204() throws Exception {
        Producto producto = buildProducto();
        Inventario inv = buildInventario(producto, 5, "Entrada");
        when(inventarioService.findById(1L)).thenReturn(Optional.of(inv));

        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    void eliminar_noExistente_devuelve404() throws Exception {
        when(inventarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/inventario/99"))
                .andExpect(status().isNotFound());
    }
}
