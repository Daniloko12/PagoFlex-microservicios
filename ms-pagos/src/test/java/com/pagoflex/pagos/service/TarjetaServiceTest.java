package com.pagoflex.pagos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.pagos.model.Tarjeta;
import com.pagoflex.pagos.repository.TarjetaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class TarjetaServiceTest {

    private TarjetaRepository repositorio;
    private TarjetaService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(TarjetaRepository.class);
        servicio = new TarjetaService(repositorio);
        when(repositorio.save(any(Tarjeta.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    static Tarjeta tarjeta() {
        Tarjeta tarjeta = new Tarjeta();
        tarjeta.setIdUsuario(1);
        tarjeta.setTitular("Camila Rojas");
        tarjeta.setUltimos4("4821");
        tarjeta.setMedioPago("DEBITO");
        tarjeta.setMarca("VISA");
        tarjeta.setVencimiento("2028-08");
        return tarjeta;
    }

    @Test
    void listar_devuelveLasTarjetasOrdenadas() {
        List<Tarjeta> tarjetas = List.of(tarjeta());
        when(repositorio.findAllByOrderByIdTarjetaAsc()).thenReturn(tarjetas);

        assertEquals(tarjetas, servicio.listar());
    }

    @Test
    void registrar_sinIdTomaElSiguienteYQuedaGuardada() {
        when(repositorio.maximoId()).thenReturn(3);
        Tarjeta nueva = tarjeta();
        nueva.setGuardada(null);

        Tarjeta guardada = servicio.registrar(nueva);

        assertEquals(4, guardada.getIdTarjeta());
        assertTrue(guardada.getGuardada());
        assertNotNull(guardada.getFechaRegistro());
    }

    @Test
    void registrar_conIdRepetidoEsUnConflicto() {
        Tarjeta repetida = tarjeta();
        repetida.setIdTarjeta(1);
        when(repositorio.existsById(1)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> servicio.registrar(repetida));

        assertEquals(409, error.getStatusCode().value());
    }

    @Test
    void registrar_conIdNuevoLoRespeta() {
        Tarjeta nueva = tarjeta();
        nueva.setIdTarjeta(10);
        when(repositorio.existsById(10)).thenReturn(false);

        assertEquals(10, servicio.registrar(nueva).getIdTarjeta());
    }

    @Test
    void registrar_rechazaDatosIncompletosOInvalidos() {
        Tarjeta sinTitular = tarjeta();
        sinTitular.setTitular(" ");
        Tarjeta titularNulo = tarjeta();
        titularNulo.setTitular(null);
        Tarjeta sinUsuario = tarjeta();
        sinUsuario.setIdUsuario(null);
        Tarjeta numeroCompleto = tarjeta();
        numeroCompleto.setUltimos4("4111111111111111");
        Tarjeta sinUltimos4 = tarjeta();
        sinUltimos4.setUltimos4(null);
        Tarjeta medioMalo = tarjeta();
        medioMalo.setMedioPago("EFECTIVO");
        Tarjeta marcaMala = tarjeta();
        marcaMala.setMarca("DINERS");
        Tarjeta vencimientoMalo = tarjeta();
        vencimientoMalo.setVencimiento("08/28");
        Tarjeta sinVencimiento = tarjeta();
        sinVencimiento.setVencimiento(null);

        assertEquals("La tarjeta necesita usuario y titular", rechazo(null));
        assertEquals("La tarjeta necesita usuario y titular", rechazo(sinTitular));
        assertEquals("La tarjeta necesita usuario y titular", rechazo(titularNulo));
        assertEquals("La tarjeta necesita usuario y titular", rechazo(sinUsuario));
        assertEquals("Solo se guardan los 4 últimos dígitos de la tarjeta", rechazo(numeroCompleto));
        assertEquals("Solo se guardan los 4 últimos dígitos de la tarjeta", rechazo(sinUltimos4));
        assertEquals("Medio de pago o marca no válidos", rechazo(medioMalo));
        assertEquals("Medio de pago o marca no válidos", rechazo(marcaMala));
        assertEquals("El vencimiento va en formato AAAA-MM", rechazo(vencimientoMalo));
        assertEquals("El vencimiento va en formato AAAA-MM", rechazo(sinVencimiento));
    }

    private String rechazo(Tarjeta tarjeta) {
        return assertThrows(ResponseStatusException.class, () -> servicio.registrar(tarjeta)).getReason();
    }

    @Test
    void quitar_dejaLaTarjetaComoNoGuardada() {
        Tarjeta existente = tarjeta();
        existente.setIdTarjeta(1);
        when(repositorio.findById(1)).thenReturn(Optional.of(existente));

        assertFalse(servicio.quitar(1).getGuardada());
    }

    @Test
    void quitar_unaTarjetaQueNoExisteDevuelve404() {
        when(repositorio.findById(9)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> servicio.quitar(9));

        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void existe_consultaElRepositorio() {
        when(repositorio.existsById(1)).thenReturn(true);

        assertTrue(servicio.existe(1));
        assertFalse(servicio.existe(2));
    }
}
