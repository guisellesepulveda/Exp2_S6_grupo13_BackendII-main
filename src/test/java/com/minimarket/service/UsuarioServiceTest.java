package com.minimarket.service;

import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void findAll_devuelveListado() {
        Usuario u = new Usuario();
        u.setUsername("admin");
        when(usuarioRepository.findAll()).thenReturn(List.of(u));

        List<Usuario> resultado = usuarioService.findAll();

        assertEquals(1, resultado.size());
        assertEquals("admin", resultado.get(0).getUsername());
        verify(usuarioRepository).findAll();
    }

    @Test
    void findById_existente_devuelveUsuario() {
        Usuario u = new Usuario();
        u.setUsername("cajero");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));

        Optional<Usuario> resultado = usuarioService.findById(1L);

        assertTrue(resultado.isPresent());
        assertEquals("cajero", resultado.get().getUsername());
    }

    @Test
    void findById_noExistente_devuelveEmpty() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Usuario> resultado = usuarioService.findById(99L);

        assertFalse(resultado.isPresent());
    }

    @Test
    void findByUsername_existente_devuelveUsuario() {
        Usuario u = new Usuario();
        u.setUsername("admin");
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(u));

        Optional<Usuario> resultado = usuarioService.findByUsername("admin");

        assertTrue(resultado.isPresent());
        assertEquals("admin", resultado.get().getUsername());
    }

    @Test
    void findByUsername_noExistente_devuelveEmpty() {
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(Optional.empty());

        Optional<Usuario> resultado = usuarioService.findByUsername("noexiste");

        assertFalse(resultado.isPresent());
    }

    @Test
    void save_guardaUsuario() {
        Usuario u = new Usuario();
        u.setUsername("nuevo");
        u.setPassword("pass123");
        when(usuarioRepository.save(u)).thenReturn(u);

        Usuario resultado = usuarioService.save(u);

        assertNotNull(resultado);
        assertEquals("nuevo", resultado.getUsername());
        verify(usuarioRepository).save(u);
    }

    @Test
    void deleteById_llama_repositorio() {
        usuarioService.deleteById(1L);
        verify(usuarioRepository).deleteById(1L);
    }
}
