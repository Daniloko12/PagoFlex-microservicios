package com.pagoflex.compromisos.controller;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.compromisos.service.AlmacenArchivos;
import org.junit.jupiter.api.Test;

class ArchivoControllerTest {

    @Test
    void boleta_devuelveLosBytesDeLaFotoGuardada() {
        AlmacenArchivos archivos = mock(AlmacenArchivos.class);
        when(archivos.leer("boleta-1-5.jpg")).thenReturn(new byte[]{7, 8});

        assertArrayEquals(new byte[]{7, 8}, new ArchivoController(archivos).boleta("boleta-1-5.jpg"));
    }
}
