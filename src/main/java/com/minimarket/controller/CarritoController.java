package com.minimarket.controller;

import com.minimarket.dto.CarritoRequest;
import com.minimarket.dto.CarritoResponse;
import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.service.CarritoService;
import com.minimarket.service.ProductoService;
import com.minimarket.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;

    public CarritoController(CarritoService carritoService, UsuarioService usuarioService, ProductoService productoService) {
        this.carritoService = carritoService;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
    }

    @GetMapping
    public List<CarritoResponse> listarCarrito() {
        return carritoService.findAll().stream().map(CarritoResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarritoResponse> obtenerCarritoPorId(@PathVariable Long id) {
        return carritoService.findById(id)
                .map(CarritoResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CarritoResponse> agregarProductoAlCarrito(@RequestBody CarritoRequest request) {
        Usuario usuario = usuarioService.findById(request.usuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado"));
        Producto producto = productoService.findById(request.productoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no encontrado"));
        Carrito carrito = new Carrito();
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(request.cantidad());
        return ResponseEntity.ok(CarritoResponse.from(carritoService.save(carrito)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarritoResponse> actualizarCarrito(@PathVariable Long id, @RequestBody CarritoRequest request) {
        return carritoService.findById(id)
                .map(existente -> {
                    Usuario usuario = usuarioService.findById(request.usuarioId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado"));
                    Producto producto = productoService.findById(request.productoId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no encontrado"));
                    existente.setUsuario(usuario);
                    existente.setProducto(producto);
                    existente.setCantidad(request.cantidad());
                    return ResponseEntity.ok(CarritoResponse.from(carritoService.save(existente)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProductoDelCarrito(@PathVariable Long id) {
        return carritoService.findById(id)
                .<ResponseEntity<Void>>map(c -> {
                    carritoService.deleteById(id);
                    return ResponseEntity.noContent().build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
