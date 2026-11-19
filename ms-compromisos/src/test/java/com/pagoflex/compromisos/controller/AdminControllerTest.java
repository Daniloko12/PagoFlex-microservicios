package com.pagoflex.compromisos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.pagoflex.compromisos.config.DatosIniciales;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AdminControllerTest {

    @Test
    void restablecer_vuelveACargarLosDatosDePrueba() {
        DatosIniciales datos = mock(DatosIniciales.class);

        Map<String, String> respuesta = new AdminController(datos).restablecer();

        verify(datos).restablecer();
        assertEquals("Datos de prueba cargados", respuesta.get("estado"));
    }
}
