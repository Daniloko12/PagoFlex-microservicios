package com.pagoflex.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pagoflex.usuarios.client.MovimientosClient;
import com.pagoflex.usuarios.dto.CodigoCreado;
import com.pagoflex.usuarios.dto.RecuperacionClave;
import com.pagoflex.usuarios.dto.ResultadoVerificacion;
import com.pagoflex.usuarios.dto.SolicitudCodigo;
import com.pagoflex.usuarios.dto.VerificacionCodigo;
import com.pagoflex.usuarios.model.CodigoRecuperacion;
import com.pagoflex.usuarios.model.Usuario;
import com.pagoflex.usuarios.repository.CodigoRecuperacionRepository;
import com.pagoflex.usuarios.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class RecuperacionServiceTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 10, 6, 10, 0);

    private CodigoRecuperacionRepository codigos;
    private UsuarioRepository usuarios;
    private MovimientosClient movimientos;
    private RecuperacionService servicio;
    private Usuario camila;

    @BeforeEach
    void preparar() {
        codigos = mock(CodigoRecuperacionRepository.class);
        usuarios = mock(UsuarioRepository.class);
        movimientos = mock(MovimientosClient.class);
        servicio = new RecuperacionService(codigos, usuarios, movimientos);
        camila = UsuarioServiceTest.usuario(1, "15.834.207-3", "crojas@correo.ejemplo");
        camila.setClaveHash(Claves.hashClave("15.834.207-3", "Pago#2026"));
        when(usuarios.findById(1)).thenReturn(Optional.of(camila));
        when(codigos.save(any(CodigoRecuperacion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    private CodigoRecuperacion codigoVigente(int intentos) {
        CodigoRecuperacion codigo = new CodigoRecuperacion();
        codigo.setIdCodigo(5);
        codigo.setIdUsuario(1);
        codigo.setCodigoHash(Claves.hashCodigo(1, "123456"));
        codigo.setFechaCreacion(AHORA);
        codigo.setFechaExpiracion(AHORA.plusMinutes(10));
        codigo.setIntentos(intentos);
        codigo.setUsado(false);
        when(codigos.findFirstByIdUsuarioAndUsadoFalseOrderByIdCodigoDesc(1)).thenReturn(Optional.of(codigo));
        return codigo;
    }

    @Test
    void solicitar_guardaElCodigoCifradoYAnulaLosAnteriores() {
        CodigoRecuperacion anterior = new CodigoRecuperacion();
        anterior.setUsado(false);
        when(codigos.findByIdUsuarioAndUsadoFalse(1)).thenReturn(List.of(anterior));

        CodigoCreado creado = servicio.solicitar(new SolicitudCodigo(1, "123456", AHORA));

        assertEquals(AHORA.plusMinutes(10), creado.fechaExpiracion());
        assertTrue(anterior.getUsado());
    }

    @Test
    void solicitar_sinFechaUsaLaHoraActual() {
        CodigoCreado creado = servicio.solicitar(new SolicitudCodigo(1, "654321", null));

        assertTrue(creado.fechaExpiracion().isAfter(LocalDateTime.now()));
    }

    @Test
    void solicitar_rechazaCodigoMalFormadoOCuentaInexistente() {
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> servicio.solicitar(new SolicitudCodigo(1, "12ab", AHORA))).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> servicio.solicitar(new SolicitudCodigo(1, null, AHORA))).getStatusCode().value());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> servicio.solicitar(new SolicitudCodigo(9, "123456", AHORA))).getStatusCode().value());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> servicio.solicitar(new SolicitudCodigo(null, "123456", AHORA))).getStatusCode().value());
        camila.setActivo(false);
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> servicio.solicitar(new SolicitudCodigo(1, "123456", AHORA))).getStatusCode().value());
    }

    @Test
    void verificar_codigoCorrectoIncorrectoVencidoYSinIntentos() {
        CodigoRecuperacion codigo = codigoVigente(0);

        assertEquals(new ResultadoVerificacion("CORRECTO", 3), servicio.verificar(new VerificacionCodigo(1, " 123456 ", AHORA)));
        assertEquals(new ResultadoVerificacion("INCORRECTO", 2), servicio.verificar(new VerificacionCodigo(1, "000000", AHORA)));
        assertEquals(new ResultadoVerificacion("INCORRECTO", 1), servicio.verificar(new VerificacionCodigo(1, null, AHORA)));
        assertEquals(new ResultadoVerificacion("VENCIDO", 0), servicio.verificar(new VerificacionCodigo(1, "123456", AHORA.plusMinutes(11))));
        codigo.setIntentos(3);
        assertEquals(new ResultadoVerificacion("SIN_INTENTOS", 0), servicio.verificar(new VerificacionCodigo(1, "123456", AHORA)));
    }

    @Test
    void verificar_sinCodigoVigente() {
        assertEquals("SIN_CODIGO", servicio.verificar(new VerificacionCodigo(1, "123456", AHORA)).resultado());
        assertEquals("SIN_CODIGO", servicio.verificar(new VerificacionCodigo(null, "123456", null)).resultado());
    }

    @Test
    void recuperarClave_conCodigoCorrectoGuardaLaNuevaYUsaElCodigo() {
        CodigoRecuperacion codigo = codigoVigente(0);

        ResultadoVerificacion resultado = servicio.recuperarClave(new RecuperacionClave(1, "123456", "Nueva#2027", AHORA, List.of()));

        assertEquals("CORRECTO", resultado.resultado());
        assertTrue(codigo.getUsado());
        assertEquals(Claves.hashClave("15.834.207-3", "Nueva#2027"), camila.getClaveHash());
        verify(usuarios).save(camila);
        verify(movimientos).registrar(List.of());
    }

    @Test
    void recuperarClave_conCodigoIncorrectoNoCambiaNada() {
        codigoVigente(0);

        assertEquals("INCORRECTO", servicio.recuperarClave(new RecuperacionClave(1, "999999", "Nueva#2027", AHORA, null)).resultado());
        verify(usuarios, never()).save(any(Usuario.class));
    }

    @Test
    void recuperarClave_rechazaClaveInseguraOIgualALaActual() {
        CodigoRecuperacion codigo = codigoVigente(0);

        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> servicio.recuperarClave(new RecuperacionClave(1, "123456", "corta", AHORA, null))).getStatusCode().value());
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> servicio.recuperarClave(new RecuperacionClave(1, "123456", "Pago#2026", AHORA, null))).getStatusCode().value());
        assertFalse(codigo.getUsado());
    }
}
