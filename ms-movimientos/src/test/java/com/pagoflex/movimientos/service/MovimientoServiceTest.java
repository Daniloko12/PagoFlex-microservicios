package com.pagoflex.movimientos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pagoflex.movimientos.model.Movimiento;
import com.pagoflex.movimientos.repository.MovimientoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class MovimientoServiceTest {

    private MovimientoRepository repositorio;
    private MovimientoService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(MovimientoRepository.class);
        servicio = new MovimientoService(repositorio);
    }

    private Movimiento movimiento(String tipo, String detalle) {
        Movimiento movimiento = new Movimiento();
        movimiento.setIdMovimiento(99);
        movimiento.setTipo(tipo);
        movimiento.setFecha(LocalDateTime.of(2026, 10, 6, 10, 0));
        movimiento.setIdUsuario(1);
        movimiento.setIdAutor(1);
        movimiento.setIdCompromiso(101);
        movimiento.setDetalle(detalle);
        return movimiento;
    }

    @Test
    void listar_porUsuarioUsaElOrdenDelMasNuevoAlMasAntiguo() {
        List<Movimiento> esperados = List.of(movimiento("PAGO_REGISTRADO", "Pago"));
        when(repositorio.findByIdUsuarioOrderByFechaDescIdMovimientoDesc(1)).thenReturn(esperados);

        assertEquals(esperados, servicio.listar(1, 101));
    }

    @Test
    void listar_porCompromisoUsaElOrdenCronologico() {
        List<Movimiento> esperados = List.of(movimiento("COMPROMISO_REGISTRADO", "Alta"));
        when(repositorio.findByIdCompromisoOrderByFechaAscIdMovimientoAsc(101)).thenReturn(esperados);

        assertEquals(esperados, servicio.listar(null, 101));
    }

    @Test
    void listar_sinFiltrosDevuelveTodos() {
        List<Movimiento> todos = List.of(movimiento("A", "a"), movimiento("B", "b"));
        when(repositorio.findAllByOrderByIdMovimientoAsc()).thenReturn(todos);

        assertEquals(2, servicio.listar(null, null).size());
    }

    @Test
    void registrar_guardaLosMovimientosSinElIdQueMandaElCliente() {
        Movimiento nuevo = movimiento("PAGO_REGISTRADO", "Pago de prueba");
        when(repositorio.saveAll(anyList())).thenAnswer(invocacion -> invocacion.getArgument(0));

        List<Movimiento> guardados = servicio.registrar(List.of(nuevo));

        assertEquals(1, guardados.size());
        assertNull(guardados.get(0).getIdMovimiento());
    }

    @Test
    void registrar_listaVaciaONulaEsUnError() {
        ResponseStatusException vacia = assertThrows(ResponseStatusException.class, () -> servicio.registrar(List.of()));
        assertEquals(400, vacia.getStatusCode().value());
        assertThrows(ResponseStatusException.class, () -> servicio.registrar(null));
        verify(repositorio, never()).saveAll(anyList());
    }

    @Test
    void registrar_validaTipoFechaUsuarioYDetalle() {
        Movimiento sinTipo = movimiento(" ", "detalle");
        Movimiento tipoNulo = movimiento(null, "detalle");
        Movimiento sinFecha = movimiento("A", "detalle");
        sinFecha.setFecha(null);
        Movimiento sinUsuario = movimiento("A", "detalle");
        sinUsuario.setIdUsuario(null);
        Movimiento sinDetalle = movimiento("A", "");
        Movimiento detalleNulo = movimiento("A", null);

        assertEquals("Falta el tipo del movimiento", rechazo(sinTipo));
        assertEquals("Falta el tipo del movimiento", rechazo(tipoNulo));
        assertEquals("Falta la fecha del movimiento", rechazo(sinFecha));
        assertEquals("Falta el usuario del movimiento", rechazo(sinUsuario));
        assertEquals("Falta el detalle del movimiento", rechazo(sinDetalle));
        assertEquals("Falta el detalle del movimiento", rechazo(detalleNulo));
    }

    private String rechazo(Movimiento movimiento) {
        return assertThrows(ResponseStatusException.class, () -> servicio.registrar(List.of(movimiento))).getReason();
    }
}
