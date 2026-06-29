package com.minimarket.dto;

import java.util.Set;

public record UsuarioRequest(String username, String password, Set<Long> roleIds) {}
