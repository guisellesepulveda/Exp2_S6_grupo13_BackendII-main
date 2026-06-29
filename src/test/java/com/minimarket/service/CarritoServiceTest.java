package com.minimarket.service;

import com.minimarket.entity.Carrito;
import com.minimarket.repository.CarritoRepository;
import com.minimarket.service.impl.CarritoServiceImpl;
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
class CarritoServiceTest {

    @Mock
    private CarritoRepository carritoRepository;

    @InjectMocks
    private CarritoServiceImpl carritoService;

    @Test
    void findAll_devuelveListado() {
        Carrito c = new Carrito();
        c.setCantidad(3);
        when(carritoRepository.findAll()).thenReturn(List.of(c));

        List<Carrito> resultado = carritoService.findAll();

        assertEquals(1, resultado.size());
        verify(carritoRepository).findAll();
    }

    @Test
    void findById_existente_devuelveCarrito() {
        Carrito c = new Carrito();
        c.setCantidad(2);
        when(carritoRepository.findById(1L)).thenReturn(Optional.of(c));

        Optional<Carrito> resultado = carritoService.findById(1L);

        assertTrue(resultado.isPresent());
        assertEquals(2, resultado.get().getCantidad());
    }

    @Test
    void findById_noExistente_devuelveVacio() {
        when(carritoRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Carrito> resultado = carritoService.findById(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void save_guardaCarrito() {
        Carrito c = new Carrito();
        c.setCantidad(5);
        when(carritoRepository.save(c)).thenReturn(c);

        Carrito resultado = carritoService.save(c);

        assertNotNull(resultado);
        assertEquals(5, resultado.getCantidad());
        verify(carritoRepository).save(c);
    }

    @Test
    void deleteById_llama_repositorio() {
        carritoService.deleteById(1L);
        verify(carritoRepository).deleteById(1L);
    }

    @Test
    void findByUsuarioId_devuelveListado() {
        Carrito c = new Carrito();
        when(carritoRepository.findByUsuarioId(1L)).thenReturn(List.of(c));

        List<Carrito> resultado = carritoService.findByUsuarioId(1L);

        assertEquals(1, resultado.size());
        verify(carritoRepository).findByUsuarioId(1L);
    }
}
