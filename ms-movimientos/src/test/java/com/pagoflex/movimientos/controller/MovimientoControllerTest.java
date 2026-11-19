package com.pagoflex.movimientos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.movimientos.model.Movimiento;
import com.pagoflex.movimientos.service.MovimientoService;
import java.util.List;
import org.junit.jupiter.api.Test;

class MovimientoControllerTest {

    private final MovimientoService servicio = mock(MovimientoService.class);
    private final MovimientoController controlador = new MovimientoController(servicio);

    @Test
    void listar_pasaLosFiltrosAlServicio() {
        List<Movimiento> movimientos = List.of(new Movimiento());
        when(servicio.listar(1, null)).thenReturn(movimientos);

        assertEquals(movimientos, controlador.listar(1, null));
    }

    @Test
    void registrar_devuelveLoQueGuardaElServicio() {
        List<Movimiento> movimientos = List.of(new Movimiento());
        when(servicio.registrar(movimientos)).thenReturn(movimientos);

        assertEquals(movimientos, controlador.registrar(movimientos));
    }
}
