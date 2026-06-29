package com.minimarket.dto;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

public record UsuarioResponse(Long id, String username, Set<String> roles) {
    public static UsuarioResponse from(Usuario u) {
        Set<String> roleNames = u.getRoles() != null
                ? u.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet())
                : Collections.emptySet();
        return new UsuarioResponse(u.getId(), u.getUsername(), roleNames);
    }
}
