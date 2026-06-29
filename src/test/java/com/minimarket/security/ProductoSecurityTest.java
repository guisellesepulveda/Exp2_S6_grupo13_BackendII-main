package com.minimarket.security;

import com.minimarket.controller.ProductoController;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.CategoriaService;
import com.minimarket.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@Import(SecurityConfig.class)
class ProductoSecurityTest {

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    // --- Crear producto (POST) ---

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminPuedeCrearProducto() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);
        when(categoriaService.findById(1L)).thenReturn(Optional.of(cat));

        Producto p = new Producto();
        p.setNombre("Leche");
        p.setPrecio(900.0);
        p.setStock(50);
        when(productoService.save(any())).thenReturn(p);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Leche\",\"precio\":900.0,\"stock\":50,\"categoriaId\":1}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void clienteNoPuedeCrearProducto() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Leche\",\"precio\":900.0,\"stock\":50}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    void cajeroNoPuedeCrearProducto() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Pan\",\"precio\":500.0,\"stock\":100}"))
                .andExpect(status().isForbidden());
    }

    // --- Actualizar producto (PUT) ---

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminPuedeActualizarProducto() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);
        when(categoriaService.findById(1L)).thenReturn(Optional.of(cat));

        Producto existente = new Producto();
        existente.setId(1L);
        existente.setNombre("Viejo");
        existente.setPrecio(100.0);
        existente.setStock(10);
        Producto actualizado = new Producto();
        actualizado.setId(1L);
        actualizado.setNombre("Nuevo");
        actualizado.setPrecio(200.0);
        actualizado.setStock(20);
        when(productoService.findById(1L)).thenReturn(Optional.of(existente));
        when(productoService.save(any())).thenReturn(actualizado);

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nuevo\",\"precio\":200.0,\"stock\":20,\"categoriaId\":1}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void clienteNoPuedeActualizarProducto() throws Exception {
        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nuevo\",\"precio\":200.0,\"stock\":20}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    void cajeroNoPuedeActualizarProducto() throws Exception {
        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nuevo\",\"precio\":200.0,\"stock\":20}"))
                .andExpect(status().isForbidden());
    }

    // --- Eliminar producto (DELETE) ---

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminPuedeEliminarProducto() throws Exception {
        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Arroz");
        p.setPrecio(800.0);
        p.setStock(30);
        when(productoService.findById(1L)).thenReturn(Optional.of(p));

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void clienteNoPuedeEliminarProducto() throws Exception {
        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isForbidden());
    }

    // --- Lectura (GET) — cualquier usuario autenticado puede leer ---

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void clientePuedeLeerProductos() throws Exception {
        when(productoService.findAll()).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }

    @Test
    void sinAutenticacionNoPuedeLeer() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }
}
