package com.pagoflex.pagos.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pagoflex.pagos.dto.ActualizacionCompromisosDto;
import com.pagoflex.pagos.dto.CompromisoDto;
import com.pagoflex.pagos.dto.MovimientoDto;
import com.pagoflex.pagos.dto.ReconocimientoObtenidoDto;
import feign.FeignException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ClientesTest {

    private final CompromisoDto compromiso = new CompromisoDto(102, "FOL-102", 1, 6, "Cuota", 10, 12, 15000,
            null, "PENDIENTE", 0, null, 13, null);

    @Test
    void compromisos_obtenerDevuelveElCompromiso() {
        CompromisosFeign feign = mock(CompromisosFeign.class);
        when(feign.obtener(102)).thenReturn(compromiso);

        assertEquals(compromiso, new CompromisosClient(feign).obtener(102));
    }

    @Test
    void compromisos_siNoExisteRespondeBadRequest() {
        CompromisosFeign feign = mock(CompromisosFeign.class);
        when(feign.obtener(999)).thenThrow(FeignException.NotFound.class);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> new CompromisosClient(feign).obtener(999));

        assertEquals(400, error.getStatusCode().value());
        assertEquals("No existe el compromiso 999", error.getReason());
    }

    @Test
    void compromisos_actualizarSoloLlamaSiHayCambios() {
        CompromisosFeign feign = mock(CompromisosFeign.class);
        CompromisosClient cliente = new CompromisosClient(feign);

        cliente.actualizar(List.of());
        verify(feign, never()).actualizar(any());

        cliente.actualizar(List.of(compromiso));
        verify(feign).actualizar(new ActualizacionCompromisosDto(List.of(compromiso), List.of()));
    }

    @Test
    void usuarios_soloEnviaReconocimientosSiHay() {
        UsuariosFeign feign = mock(UsuariosFeign.class);
        UsuariosClient cliente = new UsuariosClient(feign);
        List<ReconocimientoObtenidoDto> reconocimientos = List.of(new ReconocimientoObtenidoDto(1, 1, LocalDateTime.of(2026, 10, 6, 10, 0), "Primer pago"));

        cliente.registrarReconocimientos(null);
        cliente.registrarReconocimientos(List.of());
        verify(feign, never()).registrarReconocimientos(any());

        cliente.registrarReconocimientos(reconocimientos);
        verify(feign).registrarReconocimientos(reconocimientos);
    }

    @Test
    void movimientos_soloEnviaSiHayMovimientos() {
        MovimientosFeign feign = mock(MovimientosFeign.class);
        MovimientosClient cliente = new MovimientosClient(feign);
        List<MovimientoDto> movimientos = List.of(new MovimientoDto(null, "PAGO_REGISTRADO", LocalDateTime.of(2026, 10, 6, 10, 0), 1, 1, 102, "Pago"));

        cliente.registrar(null);
        cliente.registrar(List.of());
        verify(feign, never()).registrar(any());

        cliente.registrar(movimientos);
        verify(feign).registrar(movimientos);
    }
}
