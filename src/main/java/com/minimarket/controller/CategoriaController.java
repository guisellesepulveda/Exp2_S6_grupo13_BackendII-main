package com.minimarket.controller;

import com.minimarket.dto.CategoriaRequest;
import com.minimarket.dto.CategoriaResponse;
import com.minimarket.entity.Categoria;
import com.minimarket.service.CategoriaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public List<CategoriaResponse> listarCategorias() {
        return categoriaService.findAll().stream().map(CategoriaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponse> obtenerCategoriaPorId(@PathVariable Long id) {
        return categoriaService.findById(id)
                .map(CategoriaResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CategoriaResponse> guardarCategoria(@RequestBody CategoriaRequest request) {
        Categoria categoria = new Categoria();
        categoria.setNombre(request.nombre());
        return ResponseEntity.ok(CategoriaResponse.from(categoriaService.save(categoria)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponse> actualizarCategoria(@PathVariable Long id, @RequestBody CategoriaRequest request) {
        return categoriaService.findById(id)
                .map(existente -> {
                    existente.setNombre(request.nombre());
                    return ResponseEntity.ok(CategoriaResponse.from(categoriaService.save(existente)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        return categoriaService.findById(id)
                .<ResponseEntity<Void>>map(c -> {
                    categoriaService.deleteById(id);
                    return ResponseEntity.noContent().build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
