package com.minimarket.service;

import com.minimarket.entity.Inventario;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.service.impl.InventarioServiceImpl;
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
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    @Test
    void findAll_devuelveListado() {
        Inventario inv = new Inventario();
        inv.setCantidad(100);
        inv.setTipoMovimiento("Entrada");
        when(inventarioRepository.findAll()).thenReturn(List.of(inv));

        List<Inventario> resultado = inventarioService.findAll();

        assertEquals(1, resultado.size());
        assertEquals("Entrada", resultado.get(0).getTipoMovimiento());
        verify(inventarioRepository).findAll();
    }

    @Test
    void findById_existente_devuelveInventario() {
        Inventario inv = new Inventario();
        inv.setCantidad(50);
        inv.setTipoMovimiento("Salida");
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inv));

        Optional<Inventario> resultado = inventarioService.findById(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Salida", resultado.get().getTipoMovimiento());
    }

    @Test
    void findById_noExistente_devuelveVacio() {
        when(inventarioRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Inventario> resultado = inventarioService.findById(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void save_guardaMovimiento() {
        Inventario inv = new Inventario();
        inv.setCantidad(30);
        inv.setTipoMovimiento("Entrada");
        inv.setFechaMovimiento(new Date());
        when(inventarioRepository.save(inv)).thenReturn(inv);

        Inventario resultado = inventarioService.save(inv);

        assertNotNull(resultado);
        assertEquals(30, resultado.getCantidad());
        verify(inventarioRepository).save(inv);
    }

    @Test
    void deleteById_llama_repositorio() {
        inventarioService.deleteById(1L);
        verify(inventarioRepository).deleteById(1L);
    }

    @Test
    void findByProductoId_devuelveListado() {
        Inventario inv = new Inventario();
        inv.setTipoMovimiento("Entrada");
        when(inventarioRepository.findByProductoId(1L)).thenReturn(List.of(inv));

        List<Inventario> resultado = inventarioService.findByProductoId(1L);

        assertEquals(1, resultado.size());
        verify(inventarioRepository).findByProductoId(1L);
    }
}
