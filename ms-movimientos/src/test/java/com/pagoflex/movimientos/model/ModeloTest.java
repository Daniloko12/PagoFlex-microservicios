package com.pagoflex.movimientos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ModeloTest {

    @Test
    void movimiento_guardaSusDatos() {
        Movimiento movimiento = new Movimiento();
        movimiento.setIdMovimiento(101);
        movimiento.setTipo("valor 2");
        movimiento.setFecha(LocalDateTime.of(2026, 10, 6, 10, 3));
        movimiento.setIdUsuario(104);
        movimiento.setIdAutor(105);
        movimiento.setIdCompromiso(106);
        movimiento.setDetalle("valor 7");

        assertEquals(101, movimiento.getIdMovimiento());
        assertEquals("valor 2", movimiento.getTipo());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 3), movimiento.getFecha());
        assertEquals(104, movimiento.getIdUsuario());
        assertEquals(105, movimiento.getIdAutor());
        assertEquals(106, movimiento.getIdCompromiso());
        assertEquals("valor 7", movimiento.getDetalle());
    }
}
