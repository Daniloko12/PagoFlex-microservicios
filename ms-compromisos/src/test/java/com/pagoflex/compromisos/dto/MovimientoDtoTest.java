package com.pagoflex.compromisos.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class MovimientoDtoTest {

    private final LocalDateTime fecha = LocalDateTime.of(2026, 10, 6, 10, 0);

    @Test
    void conUsuario_soloCompletaSiFalta() {
        assertEquals(7, new MovimientoDto(null, "A", fecha, null, 1, null, "a").conUsuario(7).idUsuario());
        assertEquals(7, new MovimientoDto(null, "A", fecha, 0, 1, null, "a").conUsuario(7).idUsuario());
        assertEquals(3, new MovimientoDto(null, "A", fecha, 3, 1, null, "a").conUsuario(7).idUsuario());
    }

    @Test
    void conCompromiso_soloCompletaSiFalta() {
        assertEquals(103, new MovimientoDto(null, "A", fecha, 1, 1, null, "a").conCompromiso(103).idCompromiso());
        assertEquals(103, new MovimientoDto(null, "A", fecha, 1, 1, 0, "a").conCompromiso(103).idCompromiso());
        assertEquals(102, new MovimientoDto(null, "A", fecha, 1, 1, 102, "a").conCompromiso(103).idCompromiso());
    }
}
