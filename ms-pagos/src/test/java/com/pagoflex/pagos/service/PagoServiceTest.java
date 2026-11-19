package com.pagoflex.pagos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pagoflex.pagos.client.CompromisosClient;
import com.pagoflex.pagos.client.MovimientosClient;
import com.pagoflex.pagos.client.UsuariosClient;
import com.pagoflex.pagos.dto.CompromisoDto;
import com.pagoflex.pagos.dto.MovimientoDto;
import com.pagoflex.pagos.dto.ReconocimientoObtenidoDto;
import com.pagoflex.pagos.dto.RegistroPago;
import com.pagoflex.pagos.model.Pago;
import com.pagoflex.pagos.model.Tarjeta;
import com.pagoflex.pagos.repository.PagoRepository;
import com.pagoflex.pagos.repository.TarjetaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;

class PagoServiceTest {

    private PagoRepository pagos;
    private TarjetaRepository tarjetas;
    private CompromisosClient compromisos;
    private UsuariosClient usuarios;
    private MovimientosClient movimientos;
    private PagoService servicio;

    private final List<ReconocimientoObtenidoDto> reconocimientos = List.of(
            new ReconocimientoObtenidoDto(1, 1, LocalDateTime.of(2026, 10, 6, 10, 0), "Primer pago desde la app"));
    private final List<MovimientoDto> registros = List.of(
            new MovimientoDto(null, "PAGO_REGISTRADO", LocalDateTime.of(2026, 10, 6, 10, 0), 1, 1, 102, "Pago"));

    @BeforeEach
    void preparar() {
        pagos = mock(PagoRepository.class);
        tarjetas = mock(TarjetaRepository.class);
        compromisos = mock(CompromisosClient.class);
        usuarios = mock(UsuariosClient.class);
        movimientos = mock(MovimientosClient.class);
        servicio = new PagoService(pagos, tarjetas, new TarjetaService(tarjetas), compromisos, usuarios, movimientos);
        when(pagos.save(any(Pago.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(compromisos.obtener(102)).thenReturn(compromiso("VENCIDO"));
    }

    static CompromisoDto compromiso(String estado) {
        return new CompromisoDto(102, "FOL-102", 1, 6, "Cuota social octubre", 10, 12, 15000,
                LocalDate.of(2026, 10, 5), estado, 2000, null, 13, LocalDateTime.of(2026, 9, 1, 9, 0));
    }

    static Pago pago() {
        Pago pago = new Pago();
        pago.setIdCompromiso(102);
        pago.setMontoPagado(17000);
        pago.setCanal("APP");
        pago.setMedioPago("DEBITO");
        pago.setIdTarjeta(1);
        pago.setFechaHora(LocalDateTime.of(2026, 10, 6, 10, 0));
        return pago;
    }

    private RegistroPago registro(Pago pago, Tarjeta nueva, CompromisoDto siguiente) {
        return new RegistroPago(pago, nueva, null, siguiente, reconocimientos, registros);
    }

    @Test
    void listar_devuelveLosPagosOrdenados() {
        List<Pago> lista = List.of(pago());
        when(pagos.findAllByOrderByIdPagoAsc()).thenReturn(lista);

        assertEquals(lista, servicio.listar());
    }

    @Test
    @SuppressWarnings("unchecked")
    void registrar_guardaElPagoYAvisaACompromisosUsuariosYMovimientos() {
        when(tarjetas.existsById(1)).thenReturn(true);
        when(pagos.maximoId()).thenReturn(7);
        Pago anterior = pago();
        anterior.setNumeroComprobante("CPR-000041");
        Pago sinNumero = pago();
        Pago otroFormato = pago();
        otroFormato.setNumeroComprobante("MANUAL-9");
        when(pagos.findAll()).thenReturn(List.of(anterior, sinNumero, otroFormato));
        CompromisoDto siguiente = compromiso("PENDIENTE");

        Pago guardado = servicio.registrar(registro(pago(), null, siguiente));

        assertEquals(8, guardado.getIdPago());
        assertEquals("CPR-000042", guardado.getNumeroComprobante());
        ArgumentCaptor<List<CompromisoDto>> cambios = ArgumentCaptor.forClass(List.class);
        verify(compromisos).actualizar(cambios.capture());
        assertEquals("PAGADO", cambios.getValue().get(0).estado());
        assertEquals(siguiente, cambios.getValue().get(1));
        verify(usuarios).registrarReconocimientos(reconocimientos);
        verify(movimientos).registrar(registros);
    }

    @Test
    @SuppressWarnings("unchecked")
    void registrar_usaElCompromisoQueMandaLaApp() {
        when(tarjetas.existsById(1)).thenReturn(true);
        CompromisoDto pagadoPorLaApp = compromiso("PAGADO");
        Pago pago = pago();
        pago.setIdPago(30);
        pago.setNumeroComprobante("CPR-000030");

        servicio.registrar(new RegistroPago(pago, null, pagadoPorLaApp, null, List.of(), List.of()));

        ArgumentCaptor<List<CompromisoDto>> cambios = ArgumentCaptor.forClass(List.class);
        verify(compromisos).actualizar(cambios.capture());
        assertEquals(List.of(pagadoPorLaApp), cambios.getValue());
    }

    @Test
    void registrar_conTarjetaNuevaLaGuardaYLaUsa() {
        when(tarjetas.maximoId()).thenReturn(4);
        Pago pago = pago();
        pago.setIdTarjeta(null);
        pago.setFechaHora(null);

        Pago guardado = servicio.registrar(registro(pago, TarjetaServiceTest.tarjeta(), null));

        assertEquals(5, guardado.getIdTarjeta());
        assertNotNull(guardado.getFechaHora());
        verify(tarjetas).save(any(Tarjeta.class));
    }

    @Test
    void registrar_conTarjetaNuevaRespetaLaTarjetaQueYaVenia() {
        Pago pago = pago();
        pago.setIdTarjeta(2);

        assertEquals(2, servicio.registrar(registro(pago, TarjetaServiceTest.tarjeta(), null)).getIdTarjeta());
    }

    @Test
    void registrar_sinTarjetaPagaPorTransferencia() {
        Pago pago = pago();
        pago.setIdTarjeta(null);
        pago.setMedioPago("TRANSFERENCIA");

        assertEquals(null, servicio.registrar(registro(pago, null, null)).getIdTarjeta());
    }

    @Test
    void registrar_conUnaTarjetaQueNoExisteEsUnError() {
        when(tarjetas.existsById(1)).thenReturn(false);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> servicio.registrar(registro(pago(), null, null)));

        assertEquals("No existe la tarjeta 1", error.getReason());
        verify(pagos, never()).save(any(Pago.class));
    }

    @Test
    void registrar_unCompromisoYaPagadoOAnuladoNoSePaga() {
        when(pagos.existsByIdCompromiso(102)).thenReturn(true);
        ResponseStatusException repetido = assertThrows(ResponseStatusException.class, () -> servicio.registrar(registro(pago(), null, null)));
        assertEquals("Ese compromiso ya está pagado", repetido.getReason());

        when(pagos.existsByIdCompromiso(102)).thenReturn(false);
        when(compromisos.obtener(102)).thenReturn(compromiso("ANULADO"));
        ResponseStatusException anulado = assertThrows(ResponseStatusException.class, () -> servicio.registrar(registro(pago(), null, null)));
        assertEquals("El compromiso está anulado y no se puede pagar", anulado.getReason());

        when(compromisos.obtener(102)).thenReturn(compromiso("PAGADO"));
        ResponseStatusException pagado = assertThrows(ResponseStatusException.class, () -> servicio.registrar(registro(pago(), null, null)));
        assertEquals(409, pagado.getStatusCode().value());
        verify(compromisos, never()).actualizar(anyList());
    }

    @Test
    void registrar_conUnIdDePagoRepetidoEsUnConflicto() {
        when(tarjetas.existsById(1)).thenReturn(true);
        Pago pago = pago();
        pago.setIdPago(5);
        when(pagos.existsById(5)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> servicio.registrar(registro(pago, null, null)));

        assertEquals("Ya existe el pago 5", error.getReason());
    }

    @Test
    void registrar_validaCompromisoMontoCanalYMedio() {
        Pago sinCompromiso = pago();
        sinCompromiso.setIdCompromiso(null);
        Pago montoCero = pago();
        montoCero.setMontoPagado(0);
        Pago sinMonto = pago();
        sinMonto.setMontoPagado(null);
        Pago canalMalo = pago();
        canalMalo.setCanal("CAJERO");
        Pago medioMalo = pago();
        medioMalo.setMedioPago("EFECTIVO");

        assertEquals("El pago necesita el compromiso que se paga", rechazo(null));
        assertEquals("El pago necesita el compromiso que se paga", rechazo(sinCompromiso));
        assertEquals("El monto pagado debe ser mayor a cero", rechazo(montoCero));
        assertEquals("El monto pagado debe ser mayor a cero", rechazo(sinMonto));
        assertEquals("Canal o medio de pago no válidos", rechazo(canalMalo));
        assertEquals("Canal o medio de pago no válidos", rechazo(medioMalo));
    }

    private String rechazo(Pago pago) {
        return assertThrows(ResponseStatusException.class, () -> servicio.registrar(registro(pago, null, null))).getReason();
    }
}
