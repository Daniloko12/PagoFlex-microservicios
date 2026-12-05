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
import com.pagoflex.compromisos.dto.ActualizacionCompromisos;
import com.pagoflex.compromisos.dto.MovimientoDto;
import com.pagoflex.compromisos.dto.RegistroAnulacion;
import com.pagoflex.compromisos.dto.RegistroCompromiso;
import com.pagoflex.compromisos.model.Anulacion;
import com.pagoflex.compromisos.model.Boleta;
import com.pagoflex.compromisos.model.Compromiso;
import com.pagoflex.compromisos.repository.AnulacionRepository;
import com.pagoflex.compromisos.repository.BoletaRepository;
import com.pagoflex.compromisos.repository.CompromisoRepository;
import com.pagoflex.compromisos.repository.EmpresaClienteRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;

class CompromisoServiceTest {

    static final LocalDateTime REGISTRO = LocalDateTime.of(2026, 9, 1, 9, 0);

    private CompromisoRepository compromisos;
    private AnulacionRepository anulaciones;
    private BoletaRepository boletas;
    private MovimientosClient movimientos;
    private AlmacenArchivos archivos;
    private CompromisoService servicio;

    private final List<MovimientoDto> registros = List.of(
            new MovimientoDto(null, "COMPROMISO_REGISTRADO", REGISTRO, 1, 13, null, "Alta"));

    @BeforeEach
    void preparar() {
        compromisos = mock(CompromisoRepository.class);
        anulaciones = mock(AnulacionRepository.class);
        boletas = mock(BoletaRepository.class);
        EmpresaClienteRepository empresas = mock(EmpresaClienteRepository.class);
        movimientos = mock(MovimientosClient.class);
        archivos = mock(AlmacenArchivos.class);
        servicio = new CompromisoService(compromisos, anulaciones, boletas, empresas, movimientos, archivos);
        when(empresas.existsById(6)).thenReturn(true);
        when(compromisos.save(any(Compromiso.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(anulaciones.save(any(Anulacion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    static Compromiso compromiso(Integer id, String estado) {
        Compromiso compromiso = new Compromiso();
        compromiso.setIdCompromiso(id);
        compromiso.setFolio("CP-2026-0102");
        compromiso.setIdUsuarioFinal(1);
        compromiso.setIdEmpresa(6);
        compromiso.setConcepto("Cuota social octubre");
        compromiso.setNumeroCuota(10);
        compromiso.setTotalCuotas(12);
        compromiso.setMonto(15000);
        compromiso.setFechaVencimiento(LocalDate.of(2026, 10, 5));
        compromiso.setEstado(estado);
        compromiso.setFechaCambioEstado(REGISTRO);
        compromiso.setIdAdminRegistro(13);
        compromiso.setFechaRegistro(REGISTRO);
        return compromiso;
    }

    private Compromiso nuevo() {
        Compromiso compromiso = compromiso(null, null);
        compromiso.setFolio(null);
        compromiso.setFechaRegistro(null);
        compromiso.setFechaCambioEstado(null);
        compromiso.setRecargoAplicado(null);
        return compromiso;
    }

    @Test
    void listarObtenerYBoleta_usanLosRepositorios() {
        Compromiso existente = compromiso(102, "VENCIDO");
        Boleta boleta = new Boleta();
        when(compromisos.findAllByOrderByIdCompromisoAsc()).thenReturn(List.of(existente));
        when(compromisos.findById(102)).thenReturn(Optional.of(existente));
        when(boletas.findById(102)).thenReturn(Optional.of(boleta));
        when(anulaciones.findAllByOrderByIdCompromisoAsc()).thenReturn(List.of());

        assertEquals(List.of(existente), servicio.listar());
        assertEquals(existente, servicio.obtener(102));
        assertEquals(boleta, servicio.boletaDe(102));
        assertEquals(List.of(), servicio.anulaciones());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> servicio.obtener(999)).getStatusCode().value());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> servicio.boletaDe(999)).getStatusCode().value());
    }

    @Test
    void registrar_completaIdFolioEstadoYFechasYGuardaLaBoleta() {
        when(compromisos.maximoId()).thenReturn(119);
        byte[] foto = {1, 2, 3};
        when(archivos.guardar("boleta-120", foto)).thenReturn("boleta-120-5.jpg");

        Compromiso guardado = servicio.registrar(new RegistroCompromiso(nuevo(), foto, registros));

        assertEquals(120, guardado.getIdCompromiso());
        assertEquals("PENDIENTE", guardado.getEstado());
        assertEquals(0, guardado.getRecargoAplicado());
        assertNotNull(guardado.getFechaRegistro());
        assertEquals(guardado.getFechaRegistro(), guardado.getFechaCambioEstado());
        assertEquals(String.format("CP-%d-0120", guardado.getFechaRegistro().getYear()), guardado.getFolio());
        ArgumentCaptor<Boleta> boleta = ArgumentCaptor.forClass(Boleta.class);
        verify(boletas).save(boleta.capture());
        assertEquals(120, boleta.getValue().getIdCompromiso());
        assertEquals("/api/archivos/boletas/boleta-120-5.jpg", boleta.getValue().getUrl());
        verify(movimientos).registrar(List.of(registros.get(0).conCompromiso(120)));
    }

    @Test
    void registrar_sinBoletaNoGuardaFoto() {
        servicio.registrar(new RegistroCompromiso(compromiso(130, "PENDIENTE"), null, null));
        servicio.registrar(new RegistroCompromiso(compromiso(131, "PENDIENTE"), new byte[0], null));

        verify(boletas, never()).save(any(Boleta.class));
        verify(movimientos, never()).registrar(registros);
    }

    @Test
    void registrar_rechazaBoletaPesadaIdRepetidoYDatosFaltantes() {
        byte[] pesada = new byte[5 * 1024 * 1024 + 1];
        assertEquals(413, assertThrows(ResponseStatusException.class,
                () -> servicio.registrar(new RegistroCompromiso(compromiso(140, null), pesada, null))).getStatusCode().value());
        when(compromisos.existsById(102)).thenReturn(true);
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> servicio.registrar(new RegistroCompromiso(compromiso(102, "PENDIENTE"), null, null))).getStatusCode().value());
        assertEquals("Faltan los datos del compromiso", rechazo(null));
    }

    @Test
    void registrar_sinQuienLoRegistraNoSeAceptaPorqueElClienteNoCreaCompromisos() {
        Compromiso delCliente = compromiso(160, "PENDIENTE");
        delCliente.setIdAdminRegistro(null);

        assertEquals("Solo un administrador o la empresa que cobra puede registrar compromisos", rechazo(delCliente));
        verify(compromisos, never()).save(any(Compromiso.class));
    }

    @Test
    void registrar_validaCadaDatoObligatorio() {
        Compromiso sinPersona = compromiso(150, "PENDIENTE");
        sinPersona.setIdUsuarioFinal(null);
        Compromiso empresaInexistente = compromiso(150, "PENDIENTE");
        empresaInexistente.setIdEmpresa(99);
        Compromiso sinEmpresa = compromiso(150, "PENDIENTE");
        sinEmpresa.setIdEmpresa(null);
        Compromiso sinConcepto = compromiso(150, "PENDIENTE");
        sinConcepto.setConcepto(" ");
        Compromiso montoCero = compromiso(150, "PENDIENTE");
        montoCero.setMonto(0);
        Compromiso sinMonto = compromiso(150, "PENDIENTE");
        sinMonto.setMonto(null);
        Compromiso sinVencimiento = compromiso(150, "PENDIENTE");
        sinVencimiento.setFechaVencimiento(null);
        Compromiso estadoMalo = compromiso(150, "PERDIDO");

        assertEquals("Falta la persona a la que se le cobra", rechazo(sinPersona));
        assertEquals("No existe la organización indicada", rechazo(empresaInexistente));
        assertEquals("No existe la organización indicada", rechazo(sinEmpresa));
        assertEquals("Falta el concepto", rechazo(sinConcepto));
        assertEquals("El monto debe ser mayor a cero", rechazo(montoCero));
        assertEquals("El monto debe ser mayor a cero", rechazo(sinMonto));
        assertEquals("Falta la fecha de vencimiento", rechazo(sinVencimiento));
        assertEquals("Estado no válido: PERDIDO", rechazo(estadoMalo));
    }

    private String rechazo(Compromiso compromiso) {
        return assertThrows(ResponseStatusException.class,
                () -> servicio.registrar(new RegistroCompromiso(compromiso, null, null))).getReason();
    }

    @Test
    void actualizar_guardaLosExistentesYCreaLosNuevos() {
        when(compromisos.existsById(102)).thenReturn(true);
        when(compromisos.maximoId()).thenReturn(119);
        Compromiso pagado = compromiso(102, "PAGADO");
        pagado.setRecargoAplicado(null);
        Compromiso siguienteCuota = nuevo();
        Compromiso conIdNuevo = compromiso(200, "PENDIENTE");

        List<Compromiso> guardados = servicio.actualizar(new ActualizacionCompromisos(List.of(pagado, siguienteCuota, conIdNuevo), registros));

        assertEquals(3, guardados.size());
        assertEquals(0, guardados.get(0).getRecargoAplicado());
        assertEquals(120, guardados.get(1).getIdCompromiso());
        assertEquals(200, guardados.get(2).getIdCompromiso());
        verify(movimientos).registrar(registros);
    }

    @Test
    void actualizar_sinCompromisosEsUnError() {
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar(new ActualizacionCompromisos(List.of(), null))).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar(new ActualizacionCompromisos(null, null))).getStatusCode().value());
    }

    @Test
    void actualizar_validaFolioYFechasDeLosExistentes() {
        when(compromisos.existsById(102)).thenReturn(true);
        Compromiso sinFolio = compromiso(102, "PAGADO");
        sinFolio.setFolio("");
        Compromiso sinFechas = compromiso(102, "PAGADO");
        sinFechas.setFechaCambioEstado(null);
        Compromiso sinRegistro = compromiso(102, "PAGADO");
        sinRegistro.setFechaRegistro(null);

        assertEquals("Falta el folio", rechazoActualizar(sinFolio));
        assertEquals("Faltan las fechas del compromiso", rechazoActualizar(sinFechas));
        assertEquals("Faltan las fechas del compromiso", rechazoActualizar(sinRegistro));
    }

    private String rechazoActualizar(Compromiso compromiso) {
        return assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar(new ActualizacionCompromisos(List.of(compromiso), null))).getReason();
    }

    private Anulacion anulacion(Integer idCompromiso) {
        Anulacion anulacion = new Anulacion();
        anulacion.setIdCompromiso(idCompromiso);
        anulacion.setIdAdministrador(13);
        anulacion.setMotivo("COBRO_DUPLICADO");
        anulacion.setComentario("Se cobró dos veces");
        return anulacion;
    }

    @Test
    void anular_dejaElCompromisoAnuladoConLaFechaDeLaAnulacion() {
        Compromiso existente = compromiso(102, "VENCIDO");
        when(compromisos.findById(102)).thenReturn(Optional.of(existente));

        Anulacion guardada = servicio.anular(new RegistroAnulacion(anulacion(102), null, registros));

        assertNotNull(guardada.getFecha());
        assertEquals("ANULADO", existente.getEstado());
        assertEquals(guardada.getFecha(), existente.getFechaCambioEstado());
        verify(compromisos).save(existente);
        verify(movimientos).registrar(List.of(registros.get(0).conCompromiso(102)));
    }

    @Test
    void anular_usaElCompromisoQueMandaLaApp() {
        when(compromisos.findById(102)).thenReturn(Optional.of(compromiso(102, "PENDIENTE")));
        Compromiso deLaApp = compromiso(0, "PENDIENTE");
        LocalDateTime fechaApp = LocalDateTime.of(2026, 10, 6, 11, 0);
        deLaApp.setFechaCambioEstado(fechaApp);
        Anulacion anulacion = anulacion(102);
        anulacion.setFecha(LocalDateTime.of(2026, 10, 6, 10, 0));

        servicio.anular(new RegistroAnulacion(anulacion, deLaApp, null));

        assertEquals(102, deLaApp.getIdCompromiso());
        assertEquals("ANULADO", deLaApp.getEstado());
        assertEquals(fechaApp, deLaApp.getFechaCambioEstado());
    }

    @Test
    void anular_completaLaFechaSiLaAppNoLaManda() {
        when(compromisos.findById(102)).thenReturn(Optional.of(compromiso(102, "PENDIENTE")));
        Compromiso deLaApp = compromiso(102, "PENDIENTE");
        deLaApp.setFechaCambioEstado(null);
        Anulacion anulacion = anulacion(102);
        anulacion.setFecha(LocalDateTime.of(2026, 10, 6, 10, 0));

        servicio.anular(new RegistroAnulacion(anulacion, deLaApp, null));

        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 0), deLaApp.getFechaCambioEstado());
    }

    @Test
    void anular_rechazaAnuladosPagadosYDatosIncompletos() {
        when(compromisos.findById(102)).thenReturn(Optional.of(compromiso(102, "PENDIENTE")));
        when(compromisos.findById(103)).thenReturn(Optional.of(compromiso(103, "ANULADO")));
        when(compromisos.findById(104)).thenReturn(Optional.of(compromiso(104, "PAGADO")));
        when(anulaciones.existsById(102)).thenReturn(true);
        Anulacion sinMotivo = anulacion(105);
        sinMotivo.setMotivo(" ");
        Anulacion sinAdministrador = anulacion(105);
        sinAdministrador.setIdAdministrador(null);

        assertEquals("El compromiso ya está anulado", rechazoAnular(anulacion(102)));
        assertEquals("El compromiso ya está anulado", rechazoAnular(anulacion(103)));
        assertEquals("No se puede anular un compromiso pagado", rechazoAnular(anulacion(104)));
        assertEquals("La anulación necesita compromiso, administrador y motivo", rechazoAnular(sinMotivo));
        assertEquals("La anulación necesita compromiso, administrador y motivo", rechazoAnular(sinAdministrador));
        assertEquals("La anulación necesita compromiso, administrador y motivo", rechazoAnular(anulacion(null)));
        assertEquals("La anulación necesita compromiso, administrador y motivo", rechazoAnular(null));
        verify(anulaciones, never()).save(any(Anulacion.class));
    }

    private String rechazoAnular(Anulacion anulacion) {
        return assertThrows(ResponseStatusException.class,
                () -> servicio.anular(new RegistroAnulacion(anulacion, null, null))).getReason();
    }

    @Test
    void guardarExistente_soloAceptaCompromisosQueExisten() {
        when(compromisos.existsById(102)).thenReturn(true);
        Compromiso existente = compromiso(102, "EN_REVISION");

        assertEquals(existente, servicio.guardarExistente(existente));
        assertEquals("No existe el compromiso 999", assertThrows(ResponseStatusException.class,
                () -> servicio.guardarExistente(compromiso(999, "EN_REVISION"))).getReason());
        assertEquals("No existe el compromiso null", assertThrows(ResponseStatusException.class,
                () -> servicio.guardarExistente(compromiso(null, "EN_REVISION"))).getReason());
    }
}
