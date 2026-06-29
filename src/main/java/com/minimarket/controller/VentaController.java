package com.minimarket.controller;

import com.minimarket.dto.VentaRequest;
import com.minimarket.dto.VentaResponse;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.service.UsuarioService;
import com.minimarket.service.VentaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;
    private final UsuarioService usuarioService;

    public VentaController(VentaService ventaService, UsuarioService usuarioService) {
        this.ventaService = ventaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<VentaResponse> listarVentas() {
        return ventaService.findAll().stream().map(VentaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponse> obtenerVentaPorId(@PathVariable Long id) {
        return ventaService.findById(id)
                .map(VentaResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<VentaResponse> guardarVenta(@RequestBody VentaRequest request) {
        Usuario usuario = usuarioService.findById(request.usuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado"));
        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setFecha(request.fecha());
        return ResponseEntity.ok(VentaResponse.from(ventaService.save(venta)));
    }
}
