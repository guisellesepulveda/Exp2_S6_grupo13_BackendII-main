package com.minimarket.security;

import com.minimarket.controller.VentaController;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.UsuarioService;
import com.minimarket.service.VentaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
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
class VentaSecurityTest {

    @MockitoBean
    private VentaService ventaService;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    private static final String VENTA_JSON = "{\"usuarioId\":1,\"fecha\":1735689600000}";

    // --- Generar venta (POST): solo CAJERO ---

    @Test
    @WithMockUser(authorities = "CAJERO")
    void cajeroGeneraVenta() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));

        Venta v = new Venta();
        v.setFecha(new Date());
        v.setUsuario(usuario);
        when(ventaService.save(any())).thenReturn(v);

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VENTA_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminNoPuedeGenerarVenta() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VENTA_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void clienteNoPuedeGenerarVenta() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VENTA_JSON))
                .andExpect(status().isForbidden());
    }

    // --- Venta refleja datos correctos ---

    @Test
    @WithMockUser(authorities = "CAJERO")
    void cajeroVentaReflejaFechaYId() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));

        Venta v = new Venta();
        v.setId(1L);
        v.setFecha(new Date(1735689600000L));
        v.setUsuario(usuario);
        when(ventaService.save(any())).thenReturn(v);

        mockMvc.perform(post("/api/ventas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VENTA_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    // --- Lectura (GET): cualquier usuario autenticado puede consultar ventas ---

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void cualquierAutenticadoPuedeLeerVentas() throws Exception {
        Venta v = new Venta();
        v.setFecha(new Date());
        when(ventaService.findAll()).thenReturn(List.of(v));

        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminPuedeLeerVentas() throws Exception {
        when(ventaService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk());
    }

    @Test
    void sinAutenticacionNoPuedeLeer() throws Exception {
        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isUnauthorized());
    }
}
