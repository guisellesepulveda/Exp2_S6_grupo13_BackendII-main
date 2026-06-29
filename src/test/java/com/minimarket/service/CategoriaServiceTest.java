package com.minimarket.service;

import com.minimarket.entity.Categoria;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.service.impl.CategoriaServiceImpl;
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
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    @Test
    void findAll_devuelveListado() {
        Categoria c = new Categoria();
        c.setNombre("Lacteos");
        when(categoriaRepository.findAll()).thenReturn(List.of(c));

        List<Categoria> resultado = categoriaService.findAll();

        assertEquals(1, resultado.size());
        assertEquals("Lacteos", resultado.get(0).getNombre());
        verify(categoriaRepository).findAll();
    }

    @Test
    void findById_existente_devuelveCategoria() {
        Categoria c = new Categoria();
        c.setNombre("Bebidas");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(c));

        Optional<Categoria> resultado = categoriaService.findById(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Bebidas", resultado.get().getNombre());
    }

    @Test
    void findById_noExistente_devuelveVacio() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Categoria> resultado = categoriaService.findById(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void save_guardaCategoria() {
        Categoria c = new Categoria();
        c.setNombre("Snacks");
        when(categoriaRepository.save(c)).thenReturn(c);

        Categoria resultado = categoriaService.save(c);

        assertNotNull(resultado);
        assertEquals("Snacks", resultado.getNombre());
        verify(categoriaRepository).save(c);
    }

    @Test
    void deleteById_llama_repositorio() {
        categoriaService.deleteById(1L);
        verify(categoriaRepository).deleteById(1L);
    }
}
