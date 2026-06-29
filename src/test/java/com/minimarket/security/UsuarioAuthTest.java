package com.minimarket.security;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioAuthTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    // --- Autenticación válida ---

    @Test
    void autenticacionValida_cargaUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");
        usuario.setPassword("hashedpass");
        usuario.setRoles(Set.of(new Rol("ADMIN")));
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario));

        UserDetails details = customUserDetailsService.loadUserByUsername("admin");

        assertNotNull(details);
        assertEquals("admin", details.getUsername());
    }

    // --- Autenticación inválida ---

    @Test
    void autenticacionInvalida_lanzaExcepcion() {
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("noexiste"));
    }

    // --- Autoridades por rol ---

    @Test
    void usuarioConRolAdmin_tieneAutoridad() {
        Usuario usuario = new Usuario();
        usuario.setUsername("adminUser");
        usuario.setPassword("pass");
        usuario.setRoles(Set.of(new Rol("ADMIN")));
        when(usuarioRepository.findByUsername("adminUser")).thenReturn(Optional.of(usuario));

        UserDetails details = customUserDetailsService.loadUserByUsername("adminUser");

        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN")));
    }

    @Test
    void usuarioConRolCajero_tieneAutoridad() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cajero1");
        usuario.setPassword("pass");
        usuario.setRoles(Set.of(new Rol("CAJERO")));
        when(usuarioRepository.findByUsername("cajero1")).thenReturn(Optional.of(usuario));

        UserDetails details = customUserDetailsService.loadUserByUsername("cajero1");

        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("CAJERO")));
    }

    @Test
    void usuarioConRolCliente_tieneAutoridad() {
        Usuario usuario = new Usuario();
        usuario.setUsername("cliente1");
        usuario.setPassword("pass");
        usuario.setRoles(Set.of(new Rol("CLIENTE")));
        when(usuarioRepository.findByUsername("cliente1")).thenReturn(Optional.of(usuario));

        UserDetails details = customUserDetailsService.loadUserByUsername("cliente1");

        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("CLIENTE")));
    }

    @Test
    void usuarioConMultiplesRoles_tieneTodasLasAutoridades() {
        Usuario usuario = new Usuario();
        usuario.setUsername("superuser");
        usuario.setPassword("pass");
        usuario.setRoles(Set.of(new Rol("ADMIN"), new Rol("CAJERO")));
        when(usuarioRepository.findByUsername("superuser")).thenReturn(Optional.of(usuario));

        UserDetails details = customUserDetailsService.loadUserByUsername("superuser");

        assertEquals(2, details.getAuthorities().size());
    }

    // --- Codificación de contraseña ---

    @Test
    void passwordEncoderCodificaCorrectamente() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String raw = "password123";
        String encoded = encoder.encode(raw);

        assertNotEquals(raw, encoded);
        assertTrue(encoder.matches(raw, encoded));
    }

    @Test
    void passwordEncoderRechazaContrasenaIncorrecta() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encoded = encoder.encode("correcta");

        assertFalse(encoder.matches("incorrecta", encoded));
    }
}
