package com.minimarket.controller;

import com.minimarket.dto.InventarioRequest;
import com.minimarket.dto.InventarioResponse;
import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.service.InventarioService;
import com.minimarket.service.ProductoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
public class InventarioController {

    private final InventarioService inventarioService;
    private final ProductoService productoService;

    public InventarioController(InventarioService inventarioService, ProductoService productoService) {
        this.inventarioService = inventarioService;
        this.productoService = productoService;
    }

    @GetMapping
    public List<InventarioResponse> listarMovimientosDeInventario() {
        return inventarioService.findAll().stream().map(InventarioResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventarioResponse> obtenerMovimientoPorId(@PathVariable Long id) {
        return inventarioService.findById(id)
                .map(InventarioResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<InventarioResponse> registrarMovimiento(@RequestBody InventarioRequest request) {
        Producto producto = productoService.findById(request.productoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no encontrado"));
        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setCantidad(request.cantidad());
        inventario.setTipoMovimiento(request.tipoMovimiento());
        inventario.setFechaMovimiento(request.fechaMovimiento());
        return ResponseEntity.ok(InventarioResponse.from(inventarioService.save(inventario)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventarioResponse> actualizarMovimiento(@PathVariable Long id, @RequestBody InventarioRequest request) {
        return inventarioService.findById(id)
                .map(existente -> {
                    Producto producto = productoService.findById(request.productoId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no encontrado"));
                    existente.setProducto(producto);
                    existente.setCantidad(request.cantidad());
                    existente.setTipoMovimiento(request.tipoMovimiento());
                    existente.setFechaMovimiento(request.fechaMovimiento());
                    return ResponseEntity.ok(InventarioResponse.from(inventarioService.save(existente)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMovimiento(@PathVariable Long id) {
        return inventarioService.findById(id)
                .<ResponseEntity<Void>>map(inv -> {
                    inventarioService.deleteById(id);
                    return ResponseEntity.noContent().build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
