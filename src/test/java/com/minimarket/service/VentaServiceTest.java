package com.minimarket.service;

import com.minimarket.entity.Venta;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    @Test
    void findAll_devuelveListado() {
        Venta v = new Venta();
        v.setFecha(new Date());
        when(ventaRepository.findAll()).thenReturn(List.of(v));

        List<Venta> resultado = ventaService.findAll();

        assertEquals(1, resultado.size());
        assertNotNull(resultado.get(0).getFecha());
        verify(ventaRepository).findAll();
    }

    @Test
    void findById_existente_devuelveVenta() {
        Venta v = new Venta();
        v.setFecha(new Date());
        when(ventaRepository.findById(1L)).thenReturn(Optional.of(v));

        Optional<Venta> resultado = ventaService.findById(1L);

        assertTrue(resultado.isPresent());
        assertNotNull(resultado.get().getFecha());
    }

    @Test
    void findById_noExistente_devuelveVacio() {
        when(ventaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Venta> resultado = ventaService.findById(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void save_guardaVenta() {
        Venta v = new Venta();
        v.setFecha(new Date());
        when(ventaRepository.save(v)).thenReturn(v);

        Venta resultado = ventaService.save(v);

        assertNotNull(resultado);
        verify(ventaRepository).save(v);
    }

    @Test
    void findByUsuarioId_devuelveListado() {
        Venta v = new Venta();
        v.setFecha(new Date());
        when(ventaRepository.findByUsuarioId(1L)).thenReturn(List.of(v));

        List<Venta> resultado = ventaService.findByUsuarioId(1L);

        assertEquals(1, resultado.size());
        verify(ventaRepository).findByUsuarioId(1L);
    }
}
