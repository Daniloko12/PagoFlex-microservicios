package com.pagoflex.compromisos.client;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.pagoflex.compromisos.dto.MovimientoDto;
import com.pagoflex.compromisos.dto.ReconocimientoObtenidoDto;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ClientesTest {

    @Test
    void movimientos_soloEnviaSiHayMovimientos() {
        MovimientosFeign feign = mock(MovimientosFeign.class);
        MovimientosClient cliente = new MovimientosClient(feign);
        List<MovimientoDto> movimientos = List.of(new MovimientoDto(null, "COMPROMISO_REGISTRADO", LocalDateTime.of(2026, 10, 6, 10, 0), 1, 13, 120, "Alta"));

        cliente.registrar(null);
        cliente.registrar(List.of());
        verify(feign, never()).registrar(any());

        cliente.registrar(movimientos);
        verify(feign).registrar(movimientos);
    }

    @Test
    void usuarios_soloEnviaReconocimientosSiHay() {
        UsuariosFeign feign = mock(UsuariosFeign.class);
        UsuariosClient cliente = new UsuariosClient(feign);
        List<ReconocimientoObtenidoDto> reconocimientos = List.of(new ReconocimientoObtenidoDto(1, 3, LocalDateTime.of(2026, 10, 6, 10, 0), "Recomendación aceptada"));

        cliente.registrarReconocimientos(null);
        cliente.registrarReconocimientos(List.of());
        verify(feign, never()).registrarReconocimientos(any());

        cliente.registrarReconocimientos(reconocimientos);
        verify(feign).registrarReconocimientos(reconocimientos);
    }
}
