package com.minimarket.controller;

import com.minimarket.dto.ProductoResponse;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.CategoriaService;
import com.minimarket.service.ProductoService;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@Import(SecurityConfig.class)
class ProductoControllerTest {

    @MockBean
    private ProductoService productoService;

    @MockBean
    private CategoriaService categoriaService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    private Producto productoConCategoria() {
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Lacteos");
        Producto p = new Producto();
        p.setNombre("Leche");
        p.setPrecio(1500.0);
        p.setStock(10);
        p.setCategoria(cat);
        return p;
    }

    @Test
    @WithMockUser
    void listar_devuelve200() throws Exception {
        when(productoService.findAll()).thenReturn(List.of(productoConCategoria()));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_existente_devuelve200() throws Exception {
        when(productoService.findById(1L)).thenReturn(Optional.of(productoConCategoria()));

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_noExistente_devuelve404() throws Exception {
        when(productoService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void guardar_devuelve200() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Lacteos");
        when(categoriaService.findById(1L)).thenReturn(Optional.of(cat));
        when(productoService.save(any())).thenReturn(productoConCategoria());

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Arroz\",\"precio\":2000.0,\"stock\":50,\"categoriaId\":1}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void actualizar_existente_devuelve200() throws Exception {
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Lacteos");
        when(productoService.findById(1L)).thenReturn(Optional.of(productoConCategoria()));
        when(categoriaService.findById(1L)).thenReturn(Optional.of(cat));
        when(productoService.save(any())).thenReturn(productoConCategoria());

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nuevo\",\"precio\":1200.0,\"stock\":10,\"categoriaId\":1}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void actualizar_noExistente_devuelve404() throws Exception {
        when(productoService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/productos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"X\",\"precio\":100.0,\"stock\":1,\"categoriaId\":1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void eliminar_existente_devuelve204() throws Exception {
        when(productoService.findById(1L)).thenReturn(Optional.of(productoConCategoria()));

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void eliminar_noExistente_devuelve404() throws Exception {
        when(productoService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/productos/99"))
                .andExpect(status().isNotFound());
    }
}
