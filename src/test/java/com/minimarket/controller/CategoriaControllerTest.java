package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.CategoriaService;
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

@WebMvcTest(CategoriaController.class)
@Import(SecurityConfig.class)
class CategoriaControllerTest {

    @MockBean
    private CategoriaService categoriaService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void listar_devuelve200() throws Exception {
        Categoria c = new Categoria();
        c.setNombre("Lacteos");
        when(categoriaService.findAll()).thenReturn(List.of(c));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_existente_devuelve200() throws Exception {
        Categoria c = new Categoria();
        c.setNombre("Bebidas");
        when(categoriaService.findById(1L)).thenReturn(Optional.of(c));

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_noExistente_devuelve404() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/categorias/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardar_devuelve200() throws Exception {
        Categoria c = new Categoria();
        c.setNombre("Snacks");
        when(categoriaService.save(any())).thenReturn(c);

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Snacks\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizar_existente_devuelve200() throws Exception {
        Categoria existente = new Categoria();
        existente.setNombre("Vieja");
        Categoria actualizada = new Categoria();
        actualizada.setNombre("Nueva");
        when(categoriaService.findById(1L)).thenReturn(Optional.of(existente));
        when(categoriaService.save(any())).thenReturn(actualizada);

        mockMvc.perform(put("/api/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nueva\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizar_noExistente_devuelve404() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/categorias/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nueva\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminar_existente_devuelve204() throws Exception {
        Categoria c = new Categoria();
        c.setNombre("AEliminar");
        when(categoriaService.findById(1L)).thenReturn(Optional.of(c));

        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminar_noExistente_devuelve404() throws Exception {
        when(categoriaService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/categorias/99"))
                .andExpect(status().isNotFound());
    }
}
