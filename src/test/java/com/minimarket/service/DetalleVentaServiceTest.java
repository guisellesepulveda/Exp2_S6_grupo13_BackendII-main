package com.minimarket.service;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.service.impl.DetalleVentaServiceImpl;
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
class DetalleVentaServiceTest {

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @InjectMocks
    private DetalleVentaServiceImpl detalleVentaService;

    @Test
    void findAll_devuelveListado() {
        DetalleVenta d = new DetalleVenta();
        d.setCantidad(2);
        d.setPrecio(3000.0);
        when(detalleVentaRepository.findAll()).thenReturn(List.of(d));

        List<DetalleVenta> resultado = detalleVentaService.findAll();

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).getCantidad());
        verify(detalleVentaRepository).findAll();
    }

    @Test
    void findById_existente_devuelveDetalle() {
        DetalleVenta d = new DetalleVenta();
        d.setCantidad(5);
        d.setPrecio(1500.0);
        when(detalleVentaRepository.findById(1L)).thenReturn(Optional.of(d));

        Optional<DetalleVenta> resultado = detalleVentaService.findById(1L);

        assertTrue(resultado.isPresent());
        assertEquals(5, resultado.get().getCantidad());
    }

    @Test
    void findById_noExistente_devuelveVacio() {
        when(detalleVentaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<DetalleVenta> resultado = detalleVentaService.findById(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void save_guardaDetalle() {
        DetalleVenta d = new DetalleVenta();
        d.setCantidad(3);
        d.setPrecio(2500.0);
        when(detalleVentaRepository.save(d)).thenReturn(d);

        DetalleVenta resultado = detalleVentaService.save(d);

        assertNotNull(resultado);
        assertEquals(3, resultado.getCantidad());
        verify(detalleVentaRepository).save(d);
    }

    @Test
    void deleteById_llama_repositorio() {
        detalleVentaService.deleteById(1L);
        verify(detalleVentaRepository).deleteById(1L);
    }

    @Test
    void findByVentaId_devuelveListado() {
        DetalleVenta d = new DetalleVenta();
        d.setCantidad(1);
        when(detalleVentaRepository.findByVentaId(1L)).thenReturn(List.of(d));

        List<DetalleVenta> resultado = detalleVentaService.findByVentaId(1L);

        assertEquals(1, resultado.size());
        verify(detalleVentaRepository).findByVentaId(1L);
    }
}
