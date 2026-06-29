package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.CarritoService;
import com.minimarket.service.ProductoService;
import com.minimarket.service.UsuarioService;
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

@WebMvcTest(CarritoController.class)
@Import(SecurityConfig.class)
class CarritoControllerTest {

    @MockBean
    private CarritoService carritoService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private ProductoService productoService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void listar_devuelve200() throws Exception {
        Carrito c = new Carrito();
        c.setCantidad(3);
        when(carritoService.findAll()).thenReturn(List.of(c));

        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_existente_devuelve200() throws Exception {
        Carrito c = new Carrito();
        c.setCantidad(2);
        when(carritoService.findById(1L)).thenReturn(Optional.of(c));

        mockMvc.perform(get("/api/carrito/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_noExistente_devuelve404() throws Exception {
        when(carritoService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/carrito/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardar_devuelve200() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Producto producto = new Producto();
        producto.setId(1L);

        Carrito c = new Carrito();
        c.setCantidad(5);
        c.setUsuario(usuario);
        c.setProducto(producto);

        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));
        when(carritoService.save(any())).thenReturn(c);

        mockMvc.perform(post("/api/carrito")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":1,\"productoId\":1,\"cantidad\":5}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizar_existente_devuelve200() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Producto producto = new Producto();
        producto.setId(1L);

        Carrito existente = new Carrito();
        existente.setCantidad(1);
        existente.setUsuario(usuario);
        existente.setProducto(producto);

        Carrito actualizado = new Carrito();
        actualizado.setCantidad(4);
        actualizado.setUsuario(usuario);
        actualizado.setProducto(producto);

        when(carritoService.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioService.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoService.findById(1L)).thenReturn(Optional.of(producto));
        when(carritoService.save(any())).thenReturn(actualizado);

        mockMvc.perform(put("/api/carrito/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":1,\"productoId\":1,\"cantidad\":4}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizar_noExistente_devuelve404() throws Exception {
        when(carritoService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/carrito/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":1,\"productoId\":1,\"cantidad\":4}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminar_existente_devuelve204() throws Exception {
        Carrito c = new Carrito();
        c.setCantidad(2);
        when(carritoService.findById(1L)).thenReturn(Optional.of(c));

        mockMvc.perform(delete("/api/carrito/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminar_noExistente_devuelve404() throws Exception {
        when(carritoService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/carrito/99"))
                .andExpect(status().isNotFound());
    }
}
