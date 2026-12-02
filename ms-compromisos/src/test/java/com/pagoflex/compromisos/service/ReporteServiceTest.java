package com.pagoflex.compromisos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pagoflex.compromisos.client.MovimientosClient;
import com.pagoflex.compromisos.dto.ActualizacionReporte;
import com.pagoflex.compromisos.dto.MovimientoDto;
import com.pagoflex.compromisos.dto.RegistroReporte;
import com.pagoflex.compromisos.model.Compromiso;
import com.pagoflex.compromisos.model.Reporte;
import com.pagoflex.compromisos.repository.AnulacionRepository;
import com.pagoflex.compromisos.repository.BoletaRepository;
import com.pagoflex.compromisos.repository.CompromisoRepository;
import com.pagoflex.compromisos.repository.EmpresaClienteRepository;
import com.pagoflex.compromisos.repository.ReporteRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ReporteServiceTest {

    private ReporteRepository reportes;
    private CompromisoRepository compromisos;
    private MovimientosClient movimientos;
    private ReporteService servicio;

    private final List<MovimientoDto> registros = List.of(
            new MovimientoDto(null, "REPORTE_ENVIADO", LocalDateTime.of(2026, 10, 6, 10, 0), 1, 1, null, "Reporte"));

    @BeforeEach
    void preparar() {
        reportes = mock(ReporteRepository.class);
        compromisos = mock(CompromisoRepository.class);
        EmpresaClienteRepository empresas = mock(EmpresaClienteRepository.class);
        movimientos = mock(MovimientosClient.class);
        CompromisoService compromisoService = new CompromisoService(compromisos, mock(AnulacionRepository.class),
                mock(BoletaRepository.class), empresas, movimientos, mock(AlmacenArchivos.class));
        servicio = new ReporteService(reportes, compromisoService, movimientos);
        when(empresas.existsById(6)).thenReturn(true);
        when(compromisos.findById(102)).thenReturn(Optional.of(CompromisoServiceTest.compromiso(102, "VENCIDO")));
        when(compromisos.existsById(102)).thenReturn(true);
        when(reportes.save(any(Reporte.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    private Reporte reporte(Integer id) {
        Reporte reporte = new Reporte();
        reporte.setIdReporte(id);
        reporte.setIdCompromiso(102);
        reporte.setMotivo("COBRO_DUPLICADO");
        reporte.setComentario("Me cobraron dos veces");
        return reporte;
    }

    @Test
    void listar_devuelveLosReportes() {
        when(reportes.findAllByOrderByIdReporteAsc()).thenReturn(List.of(reporte(1)));

        assertEquals(1, servicio.listar().size());
    }

    @Test
    void registrar_completaNumeroEstadoYFechaYDejaElCompromisoEnRevision() {
        when(reportes.maximoId()).thenReturn(6);
        Compromiso enRevision = CompromisoServiceTest.compromiso(102, "EN_REVISION");

        Reporte guardado = servicio.registrar(new RegistroReporte(reporte(null), enRevision, registros));

        assertEquals(7, guardado.getIdReporte());
        assertEquals("REP-0007", guardado.getNumero());
        assertEquals("ABIERTO", guardado.getEstado());
        assertNotNull(guardado.getFechaCreacion());
        verify(compromisos).save(enRevision);
        verify(movimientos).registrar(List.of(registros.get(0).conCompromiso(102)));
    }

    @Test
    void registrar_respetaLosDatosQueVienenYNoTocaElCompromisoSiNoViene() {
        Reporte completo = reporte(20);
        completo.setNumero("REP-0020");
        completo.setEstado("EN_PROCESO");
        completo.setFechaCreacion(LocalDateTime.of(2026, 10, 1, 9, 0));

        Reporte guardado = servicio.registrar(new RegistroReporte(completo, null, null));

        assertEquals("REP-0020", guardado.getNumero());
        assertEquals("EN_PROCESO", guardado.getEstado());
        verify(compromisos, never()).save(any(Compromiso.class));
    }

    @Test
    void registrar_rechazaIdRepetidoCompromisoInexistenteYDatosFaltantes() {
        when(reportes.existsById(5)).thenReturn(true);
        Reporte sinMotivo = reporte(null);
        sinMotivo.setMotivo("");
        Reporte otroCompromiso = reporte(null);
        otroCompromiso.setIdCompromiso(999);
        Reporte sinCompromiso = reporte(null);
        sinCompromiso.setIdCompromiso(null);

        assertEquals(409, rechazo(reporte(5)).getStatusCode().value());
        assertEquals(404, rechazo(otroCompromiso).getStatusCode().value());
        assertEquals("El reporte necesita el compromiso y el motivo", rechazo(sinMotivo).getReason());
        assertEquals("El reporte necesita el compromiso y el motivo", rechazo(sinCompromiso).getReason());
        assertEquals("El reporte necesita el compromiso y el motivo", rechazo(null).getReason());
    }

    private ResponseStatusException rechazo(Reporte reporte) {
        return assertThrows(ResponseStatusException.class, () -> servicio.registrar(new RegistroReporte(reporte, null, null)));
    }

    private Reporte tomado() {
        Reporte reporte = reporte(null);
        reporte.setNumero("REP-0005");
        reporte.setEstado("RESUELTO");
        reporte.setFechaCreacion(LocalDateTime.of(2026, 9, 28, 12, 0));
        reporte.setIdAdministrador(13);
        reporte.setRespuesta("Se corrigió el cobro");
        return reporte;
    }

    @Test
    void actualizar_guardaElReporteConSuIdYElCompromiso() {
        when(reportes.existsById(5)).thenReturn(true);
        Compromiso corregido = CompromisoServiceTest.compromiso(102, "PENDIENTE");

        Reporte guardado = servicio.actualizar(5, new ActualizacionReporte(tomado(), corregido, registros));

        assertEquals(5, guardado.getIdReporte());
        verify(compromisos).save(corregido);
        verify(movimientos).registrar(List.of(registros.get(0).conCompromiso(102)));
    }

    @Test
    void actualizar_sinCompromisoSoloGuardaElReporte() {
        when(reportes.existsById(5)).thenReturn(true);

        servicio.actualizar(5, new ActualizacionReporte(tomado(), null, null));

        verify(compromisos, never()).save(any(Compromiso.class));
    }

    @Test
    void actualizar_rechazaReporteInexistenteODatosIncompletos() {
        when(reportes.existsById(5)).thenReturn(true);
        Reporte sinNumero = tomado();
        sinNumero.setNumero(null);
        Reporte sinEstado = tomado();
        sinEstado.setEstado(" ");
        Reporte sinFecha = tomado();
        sinFecha.setFechaCreacion(null);
        Reporte sinCompromiso = tomado();
        sinCompromiso.setIdCompromiso(null);

        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar(9, new ActualizacionReporte(tomado(), null, null))).getStatusCode().value());
        assertEquals("Faltan los datos del reporte", rechazoActualizar(null));
        assertEquals("Faltan datos del reporte", rechazoActualizar(sinNumero));
        assertEquals("Faltan datos del reporte", rechazoActualizar(sinEstado));
        assertEquals("Faltan datos del reporte", rechazoActualizar(sinFecha));
        assertEquals("Faltan datos del reporte", rechazoActualizar(sinCompromiso));
    }

    private String rechazoActualizar(Reporte reporte) {
        return assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar(5, new ActualizacionReporte(reporte, null, null))).getReason();
    }
}
