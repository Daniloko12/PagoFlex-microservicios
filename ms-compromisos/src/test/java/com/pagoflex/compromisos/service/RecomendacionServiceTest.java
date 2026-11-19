package com.pagoflex.compromisos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pagoflex.compromisos.client.UsuariosClient;
import com.pagoflex.compromisos.dto.CambioEstadoRecomendacion;
import com.pagoflex.compromisos.dto.ReconocimientoObtenidoDto;
import com.pagoflex.compromisos.dto.RegistroRecomendacion;
import com.pagoflex.compromisos.model.ContactoRecomendacion;
import com.pagoflex.compromisos.model.HistorialRecomendacion;
import com.pagoflex.compromisos.model.Recomendacion;
import com.pagoflex.compromisos.repository.ContactoRecomendacionRepository;
import com.pagoflex.compromisos.repository.HistorialRecomendacionRepository;
import com.pagoflex.compromisos.repository.RecomendacionRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class RecomendacionServiceTest {

    private RecomendacionRepository recomendaciones;
    private ContactoRecomendacionRepository contactos;
    private HistorialRecomendacionRepository historial;
    private UsuariosClient usuarios;
    private RecomendacionService servicio;

    @BeforeEach
    void preparar() {
        recomendaciones = mock(RecomendacionRepository.class);
        contactos = mock(ContactoRecomendacionRepository.class);
        historial = mock(HistorialRecomendacionRepository.class);
        usuarios = mock(UsuariosClient.class);
        servicio = new RecomendacionService(recomendaciones, contactos, historial, usuarios);
        when(recomendaciones.save(any(Recomendacion.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    private Recomendacion recomendacion(Integer id) {
        Recomendacion recomendacion = new Recomendacion();
        recomendacion.setIdRecomendacion(id);
        recomendacion.setIdUsuarioFinal(1);
        recomendacion.setNombreOrganizacion("Jardín Infantil Pequeños Exploradores");
        recomendacion.setIdRubro(2);
        recomendacion.setIdComuna(4);
        return recomendacion;
    }

    private HistorialRecomendacion cambio(Integer id) {
        HistorialRecomendacion cambio = new HistorialRecomendacion();
        cambio.setIdHistorial(id);
        cambio.setEstado("CONTACTADA");
        cambio.setIdAdministrador(13);
        return cambio;
    }

    @Test
    void listados_vienenDeLosRepositorios() {
        when(recomendaciones.findAllByOrderByIdRecomendacionAsc()).thenReturn(List.of(recomendacion(1)));
        when(contactos.findAllByOrderByIdRecomendacionAsc()).thenReturn(List.of(new ContactoRecomendacion()));
        when(historial.findAllByOrderByIdHistorialAsc()).thenReturn(List.of(cambio(1)));

        assertEquals(1, servicio.listar().size());
        assertEquals(1, servicio.contactos().size());
        assertEquals(1, servicio.historial().size());
    }

    @Test
    void registrar_completaNumeroFechaYEstadoYGuardaElContacto() {
        when(recomendaciones.maximoId()).thenReturn(2);
        ContactoRecomendacion contacto = new ContactoRecomendacion();
        contacto.setNombre("María Pérez");
        contacto.setAutorizaContacto(null);

        Recomendacion guardada = servicio.registrar(new RegistroRecomendacion(recomendacion(null), contacto));

        assertEquals(3, guardada.getIdRecomendacion());
        assertEquals("REC-0003", guardada.getNumero());
        assertEquals("RECIBIDA", guardada.getEstado());
        assertNotNull(guardada.getFecha());
        assertEquals(3, contacto.getIdRecomendacion());
        assertFalse(contacto.getAutorizaContacto());
        verify(contactos).save(contacto);
    }

    @Test
    void registrar_respetaLosDatosQueVienenYElContactoEsOpcional() {
        Recomendacion completa = recomendacion(10);
        completa.setNumero("REC-0010");
        completa.setEstado("EN_EVALUACION");
        completa.setFecha(LocalDateTime.of(2026, 10, 1, 9, 0));
        ContactoRecomendacion autoriza = new ContactoRecomendacion();
        autoriza.setNombre("Pedro Soto");
        autoriza.setAutorizaContacto(true);

        assertEquals("REC-0010", servicio.registrar(new RegistroRecomendacion(completa, null)).getNumero());
        verify(contactos, never()).save(any(ContactoRecomendacion.class));
        servicio.registrar(new RegistroRecomendacion(recomendacion(11), autoriza));
        verify(contactos).save(autoriza);
    }

    @Test
    void registrar_rechazaDatosFaltantesIdRepetidoYContactoSinNombre() {
        when(recomendaciones.existsById(1)).thenReturn(true);
        Recomendacion sinNombre = recomendacion(null);
        sinNombre.setNombreOrganizacion(" ");
        Recomendacion sinCliente = recomendacion(null);
        sinCliente.setIdUsuarioFinal(null);
        Recomendacion sinRubro = recomendacion(null);
        sinRubro.setIdRubro(null);
        Recomendacion sinComuna = recomendacion(null);
        sinComuna.setIdComuna(null);
        ContactoRecomendacion contactoSinNombre = new ContactoRecomendacion();

        String faltan = "La recomendación necesita cliente, organización, rubro y comuna";
        assertEquals(faltan, rechazo(new RegistroRecomendacion(null, null)));
        assertEquals(faltan, rechazo(new RegistroRecomendacion(sinNombre, null)));
        assertEquals(faltan, rechazo(new RegistroRecomendacion(sinCliente, null)));
        assertEquals(faltan, rechazo(new RegistroRecomendacion(sinRubro, null)));
        assertEquals(faltan, rechazo(new RegistroRecomendacion(sinComuna, null)));
        assertEquals("Ya existe la recomendación 1", rechazo(new RegistroRecomendacion(recomendacion(1), null)));
        assertEquals("Falta el nombre del contacto", rechazo(new RegistroRecomendacion(recomendacion(null), contactoSinNombre)));
    }

    private String rechazo(RegistroRecomendacion registro) {
        return assertThrows(ResponseStatusException.class, () -> servicio.registrar(registro)).getReason();
    }

    @Test
    void cambiarEstado_guardaElHistorialYEntregaElReconocimiento() {
        when(recomendaciones.existsById(1)).thenReturn(true);
        when(historial.existsById(3)).thenReturn(true);
        when(historial.maximoId()).thenReturn(8);
        Recomendacion aceptada = recomendacion(null);
        aceptada.setEstado("ACEPTADA");
        HistorialRecomendacion cambio = cambio(3);
        ReconocimientoObtenidoDto reconocimiento = new ReconocimientoObtenidoDto(1, 3, LocalDateTime.of(2026, 10, 6, 10, 0), "Tu recomendación se unió");

        Recomendacion guardada = servicio.cambiarEstado(1, new CambioEstadoRecomendacion(aceptada, cambio, reconocimiento));

        assertEquals(1, guardada.getIdRecomendacion());
        assertEquals(9, cambio.getIdHistorial());
        assertEquals(1, cambio.getIdRecomendacion());
        assertNotNull(cambio.getFecha());
        verify(historial).save(cambio);
        verify(usuarios).registrarReconocimientos(List.of(reconocimiento));
    }

    @Test
    void cambiarEstado_conHistorialNuevoYSinReconocimiento() {
        when(recomendaciones.existsById(1)).thenReturn(true);
        Recomendacion enEvaluacion = recomendacion(1);
        enEvaluacion.setEstado("EN_EVALUACION");
        HistorialRecomendacion cambio = cambio(20);
        cambio.setFecha(LocalDateTime.of(2026, 10, 2, 9, 0));
        HistorialRecomendacion sinId = cambio(null);

        servicio.cambiarEstado(1, new CambioEstadoRecomendacion(enEvaluacion, cambio, null));
        servicio.cambiarEstado(1, new CambioEstadoRecomendacion(enEvaluacion, sinId, null));

        assertEquals(20, cambio.getIdHistorial());
        assertEquals(1, sinId.getIdHistorial());
        verify(usuarios, never()).registrarReconocimientos(anyList());
    }

    @Test
    void cambiarEstado_rechazaDatosFaltantesYRecomendacionesQueNoExisten() {
        when(recomendaciones.existsById(1)).thenReturn(true);
        Recomendacion sinEstado = recomendacion(1);
        HistorialRecomendacion sinAdministrador = cambio(5);
        sinAdministrador.setIdAdministrador(null);
        HistorialRecomendacion sinEstadoHistorial = cambio(5);
        sinEstadoHistorial.setEstado(null);
        Recomendacion aceptada = recomendacion(1);
        aceptada.setEstado("ACEPTADA");

        assertEquals("Faltan la recomendación y su historial", rechazoCambio(1, new CambioEstadoRecomendacion(null, cambio(5), null)));
        assertEquals("Faltan la recomendación y su historial", rechazoCambio(1, new CambioEstadoRecomendacion(aceptada, null, null)));
        assertEquals("No existe la recomendación 9", rechazoCambio(9, new CambioEstadoRecomendacion(aceptada, cambio(5), null)));
        assertEquals("Falta el estado nuevo", rechazoCambio(1, new CambioEstadoRecomendacion(sinEstado, cambio(5), null)));
        assertEquals("El historial necesita administrador y estado", rechazoCambio(1, new CambioEstadoRecomendacion(aceptada, sinAdministrador, null)));
        assertEquals("El historial necesita administrador y estado", rechazoCambio(1, new CambioEstadoRecomendacion(aceptada, sinEstadoHistorial, null)));
    }

    private String rechazoCambio(Integer id, CambioEstadoRecomendacion cambio) {
        return assertThrows(ResponseStatusException.class, () -> servicio.cambiarEstado(id, cambio)).getReason();
    }
}
