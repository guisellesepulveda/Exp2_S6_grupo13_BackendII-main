package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.UsuarioService;
import com.minimarket.service.VentaService;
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

@WebMvcTest(VentaController.class)
@Import(SecurityConfig.class)
class VentaControllerTest {

    @MockBean
    private VentaService ventaService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void listar_devuelve200() throws Exception {
        Venta v = new Venta();
        v.setFecha(new Date());
        when(ventaService.findAll()).thenReturn(List.of(v));

        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_existente_devuelve200() throws Exception {
        Venta v = new Venta();
        v.setFecha(new Date());
        when(ventaService.findById(1L)).thenReturn(Optional.of(v));

        mockMvc.perform(get("/api/ventas/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_noExistente_devuelve404() throws Exception {
        when(ventaService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ventas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "CAJERO")
    void guardar_devuelve200() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cajero");

        Venta v = new Venta();
        v.setUsuario(usuario);
        v.setFecha(new Date(1735689600000L));

        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(ventaService.save(any())).thenReturn(v);

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":1,\"fecha\":1735689600000}"))
                .andExpect(status().isOk());
    }
}
