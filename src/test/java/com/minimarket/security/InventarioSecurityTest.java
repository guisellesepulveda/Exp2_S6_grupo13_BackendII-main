package com.minimarket.security;

import com.minimarket.controller.InventarioController;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.InventarioService;
import com.minimarket.service.ProductoService;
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

@WebMvcTest(InventarioController.class)
@Import(SecurityConfig.class)
class InventarioSecurityTest {

    @MockitoBean
    private InventarioService inventarioService;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    private static final String MOVIMIENTO_JSON =
            "{\"productoId\":1,\"cantidad\":30,\"tipoMovimiento\":\"Entrada\",\"fechaMovimiento\":1735689600000}";

    // --- Registrar movimiento (POST) ---

    @Test
    @WithMockUser(authorities = "CAJERO")
    void cajeroRegistraEntradaInventario() throws Exception {
        Producto producto = new Producto();
        producto.setId(1L);
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));

        Inventario inv = new Inventario();
        inv.setCantidad(30);
        inv.setTipoMovimiento("Entrada");
        inv.setFechaMovimiento(new Date());
        when(inventarioService.save(any())).thenReturn(inv);

        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MOVIMIENTO_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminRegistraMovimientoInventario() throws Exception {
        Producto producto = new Producto();
        producto.setId(1L);
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));

        Inventario inv = new Inventario();
        inv.setCantidad(50);
        inv.setTipoMovimiento("Entrada");
        inv.setFechaMovimiento(new Date());
        when(inventarioService.save(any())).thenReturn(inv);

        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MOVIMIENTO_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void clienteNoPuedeRegistrarMovimiento() throws Exception {
        mockMvc.perform(post("/api/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MOVIMIENTO_JSON))
                .andExpect(status().isForbidden());
    }

    // --- Actualizar movimiento (PUT) ---

    @Test
    @WithMockUser(authorities = "CAJERO")
    void cajeroActualizaMovimiento() throws Exception {
        Producto producto = new Producto();
        producto.setId(1L);
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));

        Inventario existente = new Inventario();
        existente.setCantidad(10);
        existente.setTipoMovimiento("Entrada");
        existente.setFechaMovimiento(new Date());
        Inventario actualizado = new Inventario();
        actualizado.setCantidad(20);
        actualizado.setTipoMovimiento("Salida");
        actualizado.setFechaMovimiento(new Date());
        when(inventarioService.findById(1L)).thenReturn(Optional.of(existente));
        when(inventarioService.save(any())).thenReturn(actualizado);

        mockMvc.perform(put("/api/inventario/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productoId\":1,\"cantidad\":20,\"tipoMovimiento\":\"Salida\",\"fechaMovimiento\":1735689600000}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void clienteNoPuedeActualizarMovimiento() throws Exception {
        mockMvc.perform(put("/api/inventario/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MOVIMIENTO_JSON))
                .andExpect(status().isForbidden());
    }

    // --- Eliminar movimiento (DELETE) ---

    @Test
    @WithMockUser(authorities = "ADMIN")
    void adminPuedeEliminarMovimiento() throws Exception {
        Inventario inv = new Inventario();
        inv.setCantidad(5);
        inv.setTipoMovimiento("Salida");
        inv.setFechaMovimiento(new Date());
        when(inventarioService.findById(1L)).thenReturn(Optional.of(inv));

        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void clienteNoPuedeEliminarMovimiento() throws Exception {
        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isForbidden());
    }

    // --- Lectura (GET) — cualquier usuario autenticado puede leer ---

    @Test
    @WithMockUser(authorities = "CLIENTE")
    void cualquierAutenticadoPuedeLeer() throws Exception {
        Inventario inv = new Inventario();
        inv.setCantidad(100);
        inv.setTipoMovimiento("Entrada");
        inv.setFechaMovimiento(new Date());
        when(inventarioService.findAll()).thenReturn(List.of(inv));

        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isOk());
    }

    @Test
    void sinAutenticacionNoPuedeLeer() throws Exception {
        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isUnauthorized());
    }
}
