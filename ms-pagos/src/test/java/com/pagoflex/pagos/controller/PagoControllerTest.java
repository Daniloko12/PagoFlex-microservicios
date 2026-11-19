package com.pagoflex.pagos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.pagos.dto.RegistroPago;
import com.pagoflex.pagos.model.Pago;
import com.pagoflex.pagos.model.Tarjeta;
import com.pagoflex.pagos.service.PagoService;
import com.pagoflex.pagos.service.TarjetaService;
import java.util.List;
import org.junit.jupiter.api.Test;

class PagoControllerTest {

    @Test
    void pagos_listarYRegistrarUsanElServicio() {
        PagoService servicio = mock(PagoService.class);
        PagoController controlador = new PagoController(servicio);
        Pago pago = new Pago();
        RegistroPago registro = new RegistroPago(pago, null, null, null, List.of(), List.of());
        when(servicio.listar()).thenReturn(List.of(pago));
        when(servicio.registrar(registro)).thenReturn(pago);

        assertEquals(List.of(pago), controlador.listar());
        assertEquals(pago, controlador.registrar(registro));
    }

    @Test
    void tarjetas_listarRegistrarYQuitarUsanElServicio() {
        TarjetaService servicio = mock(TarjetaService.class);
        TarjetaController controlador = new TarjetaController(servicio);
        Tarjeta tarjeta = new Tarjeta();
        when(servicio.listar()).thenReturn(List.of(tarjeta));
        when(servicio.registrar(tarjeta)).thenReturn(tarjeta);
        when(servicio.quitar(1)).thenReturn(tarjeta);

        assertEquals(List.of(tarjeta), controlador.listar());
        assertEquals(tarjeta, controlador.registrar(tarjeta));
        assertEquals(tarjeta, controlador.quitar(1));
    }
}
