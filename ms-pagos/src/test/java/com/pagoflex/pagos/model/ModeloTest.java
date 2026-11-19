package com.pagoflex.pagos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ModeloTest {

    @Test
    void pago_guardaSusDatos() {
        Pago pago = new Pago();
        pago.setIdPago(101);
        pago.setNumeroComprobante("valor 2");
        pago.setIdCompromiso(103);
        pago.setFechaHora(LocalDateTime.of(2026, 10, 6, 10, 4));
        pago.setMontoPagado(105);
        pago.setCanal("valor 6");
        pago.setMedioPago("valor 7");
        pago.setIdTarjeta(108);

        assertEquals(101, pago.getIdPago());
        assertEquals("valor 2", pago.getNumeroComprobante());
        assertEquals(103, pago.getIdCompromiso());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 4), pago.getFechaHora());
        assertEquals(105, pago.getMontoPagado());
        assertEquals("valor 6", pago.getCanal());
        assertEquals("valor 7", pago.getMedioPago());
        assertEquals(108, pago.getIdTarjeta());
    }

    @Test
    void tarjeta_guardaSusDatos() {
        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setIdTarjeta(109);
        tarjeta.setIdUsuario(110);
        tarjeta.setMedioPago("valor 11");
        tarjeta.setMarca("valor 12");
        tarjeta.setUltimos4("valor 13");
        tarjeta.setTitular("valor 14");
        tarjeta.setVencimiento("valor 15");
        tarjeta.setGuardada(true);
        tarjeta.setFechaRegistro(LocalDateTime.of(2026, 10, 6, 10, 17));

        assertEquals(109, tarjeta.getIdTarjeta());
        assertEquals(110, tarjeta.getIdUsuario());
        assertEquals("valor 11", tarjeta.getMedioPago());
        assertEquals("valor 12", tarjeta.getMarca());
        assertEquals("valor 13", tarjeta.getUltimos4());
        assertEquals("valor 14", tarjeta.getTitular());
        assertEquals("valor 15", tarjeta.getVencimiento());
        assertTrue(tarjeta.getGuardada());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 17), tarjeta.getFechaRegistro());
    }
}
