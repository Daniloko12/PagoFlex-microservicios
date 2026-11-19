package com.pagoflex.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.usuarios.model.Comuna;
import com.pagoflex.usuarios.model.Reconocimiento;
import com.pagoflex.usuarios.model.UsuarioReconocimiento;
import com.pagoflex.usuarios.repository.ComunaRepository;
import com.pagoflex.usuarios.repository.ReconocimientoRepository;
import com.pagoflex.usuarios.repository.UsuarioReconocimientoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class CatalogoServiceTest {

    private ComunaRepository comunas;
    private ReconocimientoRepository reconocimientos;
    private UsuarioReconocimientoRepository obtenidos;
    private CatalogoService servicio;

    @BeforeEach
    void preparar() {
        comunas = mock(ComunaRepository.class);
        reconocimientos = mock(ReconocimientoRepository.class);
        obtenidos = mock(UsuarioReconocimientoRepository.class);
        servicio = new CatalogoService(comunas, reconocimientos, obtenidos);
        when(obtenidos.saveAll(anyList())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(reconocimientos.existsById(1)).thenReturn(true);
    }

    private UsuarioReconocimiento obtenido(Integer idUsuario, Integer idReconocimiento) {
        UsuarioReconocimiento obtenido = new UsuarioReconocimiento();
        obtenido.setId(50);
        obtenido.setIdUsuarioFinal(idUsuario);
        obtenido.setIdReconocimiento(idReconocimiento);
        obtenido.setFechaObtencion(LocalDateTime.of(2026, 10, 6, 10, 0));
        obtenido.setMotivo("Primer pago desde la app");
        return obtenido;
    }

    @Test
    void listados_vienenDelRepositorio() {
        List<Comuna> listaComunas = List.of(new Comuna());
        List<Reconocimiento> listaReconocimientos = List.of(new Reconocimiento());
        List<UsuarioReconocimiento> listaObtenidos = List.of(new UsuarioReconocimiento());
        when(comunas.findAllByOrderByNombreAsc()).thenReturn(listaComunas);
        when(reconocimientos.findAllByOrderByIdReconocimientoAsc()).thenReturn(listaReconocimientos);
        when(obtenidos.findAllByOrderByIdAsc()).thenReturn(listaObtenidos);

        assertEquals(listaComunas, servicio.comunas());
        assertEquals(listaReconocimientos, servicio.reconocimientos());
        assertEquals(listaObtenidos, servicio.obtenidos());
    }

    @Test
    void registrarObtenidos_noRepiteReconocimientosQueElUsuarioYaTiene() {
        when(obtenidos.existsByIdUsuarioFinalAndIdReconocimiento(1, 1)).thenReturn(true);
        UsuarioReconocimiento repetido = obtenido(1, 1);
        UsuarioReconocimiento nuevo = obtenido(2, 1);

        List<UsuarioReconocimiento> guardados = servicio.registrarObtenidos(List.of(repetido, nuevo));

        assertEquals(List.of(nuevo), guardados);
        assertNull(nuevo.getId());
        assertTrue(servicio.registrarObtenidos(null).isEmpty());
    }

    @Test
    void registrarObtenidos_rechazaDatosIncompletosOReconocimientosQueNoExisten() {
        UsuarioReconocimiento sinMotivo = obtenido(1, 1);
        sinMotivo.setMotivo(null);
        UsuarioReconocimiento sinUsuario = obtenido(null, 1);
        UsuarioReconocimiento sinReconocimiento = obtenido(1, null);
        UsuarioReconocimiento sinFecha = obtenido(1, 1);
        sinFecha.setFechaObtencion(null);

        assertEquals("Faltan datos del reconocimiento", rechazo(sinMotivo));
        assertEquals("Faltan datos del reconocimiento", rechazo(sinUsuario));
        assertEquals("Faltan datos del reconocimiento", rechazo(sinReconocimiento));
        assertEquals("Faltan datos del reconocimiento", rechazo(sinFecha));
        assertEquals("No existe el reconocimiento 9", rechazo(obtenido(1, 9)));
    }

    private String rechazo(UsuarioReconocimiento obtenido) {
        return assertThrows(ResponseStatusException.class, () -> servicio.registrarObtenidos(List.of(obtenido))).getReason();
    }
}
