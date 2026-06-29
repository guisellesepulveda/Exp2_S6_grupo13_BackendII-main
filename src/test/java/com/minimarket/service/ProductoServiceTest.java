package com.minimarket.service;

import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.impl.ProductoServiceImpl;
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
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Test
    void findAll_devuelveListado() {
        Producto p = new Producto();
        p.setNombre("Leche");
        p.setPrecio(1500.0);
        p.setStock(10);
        when(productoRepository.findAll()).thenReturn(List.of(p));

        List<Producto> resultado = productoService.findAll();

        assertEquals(1, resultado.size());
        assertEquals("Leche", resultado.get(0).getNombre());
        verify(productoRepository).findAll();
    }

    @Test
    void findById_existente_devuelveProducto() {
        Producto p = new Producto();
        p.setNombre("Pan");
        p.setPrecio(800.0);
        p.setStock(20);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));

        Optional<Producto> resultado = productoService.findById(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Pan", resultado.get().getNombre());
    }

    @Test
    void findById_noExistente_devuelveVacio() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Producto> resultado = productoService.findById(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void save_guardaProducto() {
        Producto p = new Producto();
        p.setNombre("Arroz");
        p.setPrecio(2000.0);
        p.setStock(50);
        when(productoRepository.save(p)).thenReturn(p);

        Producto resultado = productoService.save(p);

        assertNotNull(resultado);
        assertEquals("Arroz", resultado.getNombre());
        verify(productoRepository).save(p);
    }

    @Test
    void deleteById_llama_repositorio() {
        productoService.deleteById(1L);
        verify(productoRepository).deleteById(1L);
    }

    @Test
    void findByCategoriaId_devuelveListado() {
        Producto p = new Producto();
        p.setNombre("Yogur");
        p.setPrecio(1200.0);
        p.setStock(15);
        when(productoRepository.findByCategoriaId(1L)).thenReturn(List.of(p));

        List<Producto> resultado = productoService.findByCategoriaId(1L);

        assertEquals(1, resultado.size());
        assertEquals("Yogur", resultado.get(0).getNombre());
        verify(productoRepository).findByCategoriaId(1L);
    }
}
