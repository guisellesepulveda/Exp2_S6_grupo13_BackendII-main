package com.minimarket.controller;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.security.config.SecurityConfig;
import com.minimarket.security.service.CustomUserDetailsService;
import com.minimarket.service.RolService;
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
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
@Import(SecurityConfig.class)
class UsuarioControllerTest {

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private RolService rolService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void listar_devuelve200() throws Exception {
        Usuario u = new Usuario();
        u.setUsername("admin");
        u.setPassword("pass");
        u.setRoles(Set.of());
        when(usuarioService.findAll()).thenReturn(List.of(u));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_existente_devuelve200() throws Exception {
        Usuario u = new Usuario();
        u.setUsername("cajero");
        u.setPassword("pass");
        u.setRoles(Set.of());
        when(usuarioService.findById(1L)).thenReturn(Optional.of(u));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void obtenerPorId_noExistente_devuelve404() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void guardar_devuelve200() throws Exception {
        Rol rol = new Rol("ROLE_USER");
        rol.setId(1L);

        Usuario u = new Usuario();
        u.setUsername("juan");
        u.setPassword("encodedpass");
        u.setRoles(Set.of(rol));

        when(rolService.findById(1L)).thenReturn(Optional.of(rol));
        when(usuarioService.save(any())).thenReturn(u);

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"juan\",\"password\":\"pass\",\"roleIds\":[1]}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizar_existente_devuelve200() throws Exception {
        Rol rol = new Rol("ROLE_USER");
        rol.setId(1L);

        Usuario existente = new Usuario();
        existente.setUsername("juan");
        existente.setPassword("encodedOld");
        existente.setRoles(Set.of(rol));

        Usuario actualizado = new Usuario();
        actualizado.setUsername("juanUpdated");
        actualizado.setPassword("encodedNew");
        actualizado.setRoles(Set.of(rol));

        when(usuarioService.findById(1L)).thenReturn(Optional.of(existente));
        when(rolService.findById(1L)).thenReturn(Optional.of(rol));
        when(usuarioService.save(any())).thenReturn(actualizado);

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"juanUpdated\",\"password\":\"newpass\",\"roleIds\":[1]}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void actualizar_noExistente_devuelve404() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/usuarios/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"x\",\"password\":\"y\",\"roleIds\":[]}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void eliminar_existente_devuelve204() throws Exception {
        Usuario u = new Usuario();
        u.setUsername("aeliminar");
        u.setPassword("pass");
        u.setRoles(Set.of());
        when(usuarioService.findById(1L)).thenReturn(Optional.of(u));

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void eliminar_noExistente_devuelve404() throws Exception {
        when(usuarioService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/usuarios/99"))
                .andExpect(status().isNotFound());
    }
}
