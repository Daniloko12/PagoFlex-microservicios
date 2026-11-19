package com.pagoflex.usuarios.client;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.pagoflex.usuarios.dto.MovimientoDto;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class MovimientosClientTest {

    @Test
    void registrar_soloLlamaAMovimientosSiHayAlgoQueGuardar() {
        MovimientosFeign feign = mock(MovimientosFeign.class);
        MovimientosClient cliente = new MovimientosClient(feign);
        List<MovimientoDto> movimientos = List.of(new MovimientoDto(null, "CLAVE_CAMBIADA", LocalDateTime.of(2026, 10, 6, 10, 0), 1, 1, null, "Cambio"));

        cliente.registrar(null);
        cliente.registrar(List.of());
        verify(feign, never()).registrar(any());

        cliente.registrar(movimientos);
        verify(feign).registrar(movimientos);
    }
}
