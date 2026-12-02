package com.pagoflex.usuarios.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ModeloTest {

    @Test
    void codigoRecuperacion_guardaSusDatos() {
        CodigoRecuperacion codigoRecuperacion = new CodigoRecuperacion();
        codigoRecuperacion.setIdCodigo(101);
        codigoRecuperacion.setIdUsuario(102);
        codigoRecuperacion.setCodigoHash("valor 3");
        codigoRecuperacion.setFechaCreacion(LocalDateTime.of(2026, 10, 6, 10, 4));
        codigoRecuperacion.setFechaExpiracion(LocalDateTime.of(2026, 10, 6, 10, 5));
        codigoRecuperacion.setIntentos(106);
        codigoRecuperacion.setUsado(true);

        assertEquals(101, codigoRecuperacion.getIdCodigo());
        assertEquals(102, codigoRecuperacion.getIdUsuario());
        assertEquals("valor 3", codigoRecuperacion.getCodigoHash());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 4), codigoRecuperacion.getFechaCreacion());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 5), codigoRecuperacion.getFechaExpiracion());
        assertEquals(106, codigoRecuperacion.getIntentos());
        assertTrue(codigoRecuperacion.getUsado());
    }

    @Test
    void comuna_guardaSusDatos() {
        Comuna comuna = new Comuna();
        comuna.setIdComuna(108);
        comuna.setNombre("valor 9");

        assertEquals(108, comuna.getIdComuna());
        assertEquals("valor 9", comuna.getNombre());
    }

    @Test
    void reconocimiento_guardaSusDatos() {
        Reconocimiento reconocimiento = new Reconocimiento();
        reconocimiento.setIdReconocimiento(110);
        reconocimiento.setNombre("valor 11");
        reconocimiento.setDescripcion("valor 12");

        assertEquals(110, reconocimiento.getIdReconocimiento());
        assertEquals("valor 11", reconocimiento.getNombre());
        assertEquals("valor 12", reconocimiento.getDescripcion());
    }

    @Test
    void usuario_guardaSusDatos() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(113);
        usuario.setRol("valor 14");
        usuario.setRut("valor 15");
        usuario.setNombres("valor 16");
        usuario.setApellidos("valor 17");
        usuario.setCorreo("valor 18");
        usuario.setTelefono("valor 19");
        usuario.setActivo(true);
        usuario.setFechaCreacion(LocalDateTime.of(2026, 10, 6, 10, 21));
        usuario.setIdComuna(122);
        usuario.setFechaIncorporacion(LocalDate.of(2026, 10, 24));
        usuario.setAvisosActivos(true);
        usuario.setDiasAnticipacion(125);
        usuario.setIdEmpresa(126);
        usuario.setAvatarUrl("valor 27");
        usuario.setClaveHash("valor 28");

        assertEquals(113, usuario.getIdUsuario());
        assertEquals("valor 14", usuario.getRol());
        assertEquals("valor 15", usuario.getRut());
        assertEquals("valor 16", usuario.getNombres());
        assertEquals("valor 17", usuario.getApellidos());
        assertEquals("valor 18", usuario.getCorreo());
        assertEquals("valor 19", usuario.getTelefono());
        assertTrue(usuario.getActivo());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 21), usuario.getFechaCreacion());
        assertEquals(122, usuario.getIdComuna());
        assertEquals(LocalDate.of(2026, 10, 24), usuario.getFechaIncorporacion());
        assertTrue(usuario.getAvisosActivos());
        assertEquals(125, usuario.getDiasAnticipacion());
        assertEquals(126, usuario.getIdEmpresa());
        assertEquals("valor 27", usuario.getAvatarUrl());
        assertEquals("valor 28", usuario.getClaveHash());
    }

    @Test
    void usuarioReconocimiento_guardaSusDatos() {
        UsuarioReconocimiento usuarioReconocimiento = new UsuarioReconocimiento();
        usuarioReconocimiento.setId(129);
        usuarioReconocimiento.setIdUsuarioFinal(130);
        usuarioReconocimiento.setIdReconocimiento(131);
        usuarioReconocimiento.setFechaObtencion(LocalDateTime.of(2026, 10, 6, 10, 32));
        usuarioReconocimiento.setMotivo("valor 33");

        assertEquals(129, usuarioReconocimiento.getId());
        assertEquals(130, usuarioReconocimiento.getIdUsuarioFinal());
        assertEquals(131, usuarioReconocimiento.getIdReconocimiento());
        assertEquals(LocalDateTime.of(2026, 10, 6, 10, 32), usuarioReconocimiento.getFechaObtencion());
        assertEquals("valor 33", usuarioReconocimiento.getMotivo());
    }
}
