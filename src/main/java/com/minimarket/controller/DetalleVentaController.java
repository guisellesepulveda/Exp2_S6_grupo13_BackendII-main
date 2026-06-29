package com.minimarket.controller;

import com.minimarket.dto.DetalleVentaRequest;
import com.minimarket.dto.DetalleVentaResponse;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Venta;
import com.minimarket.service.DetalleVentaService;
import com.minimarket.service.ProductoService;
import com.minimarket.service.VentaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/detalle-ventas")
public class DetalleVentaController {

    private final DetalleVentaService detalleVentaService;
    private final VentaService ventaService;
    private final ProductoService productoService;

    public DetalleVentaController(DetalleVentaService detalleVentaService,
                                  VentaService ventaService,
                                  ProductoService productoService) {
        this.detalleVentaService = detalleVentaService;
        this.ventaService = ventaService;
        this.productoService = productoService;
    }

    @GetMapping
    public List<DetalleVentaResponse> listarDetallesDeVenta() {
        return detalleVentaService.findAll().stream().map(DetalleVentaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetalleVentaResponse> obtenerDetallePorId(@PathVariable Long id) {
        return detalleVentaService.findById(id)
                .map(DetalleVentaResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DetalleVentaResponse> guardarDetalleVenta(@RequestBody DetalleVentaRequest request) {
        Venta venta = ventaService.findById(request.ventaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Venta no encontrada"));
        Producto producto = productoService.findById(request.productoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no encontrado"));
        DetalleVenta detalle = new DetalleVenta();
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(request.cantidad());
        detalle.setPrecio(request.precio());
        return ResponseEntity.ok(DetalleVentaResponse.from(detalleVentaService.save(detalle)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DetalleVentaResponse> actualizarDetalleVenta(@PathVariable Long id, @RequestBody DetalleVentaRequest request) {
        return detalleVentaService.findById(id)
                .map(existente -> {
                    Venta venta = ventaService.findById(request.ventaId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Venta no encontrada"));
                    Producto producto = productoService.findById(request.productoId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no encontrado"));
                    existente.setVenta(venta);
                    existente.setProducto(producto);
                    existente.setCantidad(request.cantidad());
                    existente.setPrecio(request.precio());
                    return ResponseEntity.ok(DetalleVentaResponse.from(detalleVentaService.save(existente)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDetalleVenta(@PathVariable Long id) {
        return detalleVentaService.findById(id)
                .<ResponseEntity<Void>>map(d -> {
                    detalleVentaService.deleteById(id);
                    return ResponseEntity.noContent().build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
