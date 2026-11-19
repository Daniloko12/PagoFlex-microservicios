package com.pagoflex.pagos.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class DtoTest {

    @Test
    void compromiso_pagadoCambiaElEstadoYLaFecha() {
        CompromisoDto vencido = new CompromisoDto(102, "FOL-102", 1, 6, "Cuota", 10, 12, 15000,
                LocalDate.of(2026, 10, 5), "VENCIDO", 2000, null, 13, null);
        LocalDateTime ahora = LocalDateTime.of(2026, 10, 6, 10, 0);

        CompromisoDto pagado = vencido.pagado(ahora);

        assertEquals("PAGADO", pagado.estado());
        assertEquals(ahora, pagado.fechaCambioEstado());
        assertEquals(15000, pagado.monto());
    }

    @Test
    void movimiento_completaUsuarioYCompromisoSoloSiFaltan() {
        LocalDateTime fecha = LocalDateTime.of(2026, 10, 6, 10, 0);
        MovimientoDto sinDatos = new MovimientoDto(null, "PAGO", fecha, null, 1, 0, "Pago");
        MovimientoDto conDatos = new MovimientoDto(null, "PAGO", fecha, 3, 1, 102, "Pago");

        assertEquals(7, sinDatos.conUsuario(7).idUsuario());
        assertEquals(103, sinDatos.conCompromiso(103).idCompromiso());
        assertEquals(3, conDatos.conUsuario(7).idUsuario());
        assertEquals(102, conDatos.conCompromiso(103).idCompromiso());
        assertEquals(7, new MovimientoDto(null, "PAGO", fecha, 0, 1, null, "Pago").conUsuario(7).idUsuario());
        assertEquals(103, new MovimientoDto(null, "PAGO", fecha, 0, 1, null, "Pago").conCompromiso(103).idCompromiso());
    }
}
