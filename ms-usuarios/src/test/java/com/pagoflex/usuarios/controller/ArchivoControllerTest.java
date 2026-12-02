package com.pagoflex.usuarios.controller;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.usuarios.service.AlmacenArchivos;
import org.junit.jupiter.api.Test;

class ArchivoControllerTest {

    @Test
    void avatar_devuelveLosBytesDeLaFotoGuardada() {
        AlmacenArchivos archivos = mock(AlmacenArchivos.class);
        when(archivos.leer("usuario-1-5.jpg")).thenReturn(new byte[]{7, 8});

        assertArrayEquals(new byte[]{7, 8}, new ArchivoController(archivos).avatar("usuario-1-5.jpg"));
    }
}
