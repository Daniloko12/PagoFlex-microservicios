package com.pagoflex.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pagoflex.usuarios.client.MovimientosClient;
import com.pagoflex.usuarios.dto.ActualizacionUsuario;
import com.pagoflex.usuarios.dto.CambioAvatar;
import com.pagoflex.usuarios.dto.CambioClave;
import com.pagoflex.usuarios.dto.Credenciales;
import com.pagoflex.usuarios.dto.MovimientoDto;
import com.pagoflex.usuarios.dto.RegistroUsuario;
import com.pagoflex.usuarios.model.Usuario;
import com.pagoflex.usuarios.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class UsuarioServiceTest {

    private UsuarioRepository repositorio;
    private MovimientosClient movimientos;
    private UsuarioService servicio;
    private Usuario camila;

    private final List<MovimientoDto> registros = List.of(
            new MovimientoDto(null, "PERFIL_ACTUALIZADO", LocalDateTime.of(2026, 10, 6, 10, 0), null, 1, null, "Cambio"));

    @BeforeEach
    void preparar() {
        repositorio = mock(UsuarioRepository.class);
        movimientos = mock(MovimientosClient.class);
        servicio = new UsuarioService(repositorio, movimientos);
        camila = usuario(1, "15.834.207-3", "crojas@correo.ejemplo");
        camila.setClaveHash(Claves.hashClave("15.834.207-3", "Pago#2026"));
        when(repositorio.findById(1)).thenReturn(Optional.of(camila));
        when(repositorio.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    static Usuario usuario(Integer id, String rut, String correo) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setRol("USUARIO_FINAL");
        usuario.setRut(rut);
        usuario.setNombres("Camila Andrea");
        usuario.setApellidos("Rojas Fuentes");
        usuario.setCorreo(correo);
        usuario.setTelefono("+56 9 1111 2222");
        return usuario;
    }

    @Test
    void listarYObtener_usanElRepositorio() {
        when(repositorio.findAllByOrderByIdUsuarioAsc()).thenReturn(List.of(camila));

        assertEquals(List.of(camila), servicio.listar());
        assertEquals(camila, servicio.obtener(1));
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> servicio.obtener(99)).getStatusCode().value());
    }

    @Test
    void iniciarSesion_conClaveCorrectaDevuelveElUsuario() {
        when(repositorio.findByCorreoIgnoreCase("crojas@correo.ejemplo")).thenReturn(Optional.of(camila));

        assertEquals(camila, servicio.iniciarSesion(new Credenciales("  crojas@correo.ejemplo ", "Pago#2026")));
    }

    @Test
    void iniciarSesion_conClaveIncorrectaODatosFaltantesEsUnError() {
        when(repositorio.findByCorreoIgnoreCase("crojas@correo.ejemplo")).thenReturn(Optional.of(camila));

        ResponseStatusException incorrecta = assertThrows(ResponseStatusException.class,
                () -> servicio.iniciarSesion(new Credenciales("crojas@correo.ejemplo", "Otra#2026")));
        assertEquals(401, incorrecta.getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> servicio.iniciarSesion(null)).getStatusCode().value());
        assertThrows(ResponseStatusException.class, () -> servicio.iniciarSesion(new Credenciales(null, "x")));
        assertThrows(ResponseStatusException.class, () -> servicio.iniciarSesion(new Credenciales("a@b.cl", null)));
    }

    @Test
    void registrar_creaLaCuentaConHashYAvisaElMovimiento() {
        when(repositorio.maximoId()).thenReturn(13);
        Usuario nuevo = usuario(null, "111111111", " erivas@gmail.com ");
        nuevo.setActivo(null);

        Usuario guardado = servicio.registrar(new RegistroUsuario(nuevo, "Nueva#2027", registros));

        assertEquals(14, guardado.getIdUsuario());
        assertEquals("11.111.111-1", guardado.getRut());
        assertEquals("erivas@gmail.com", guardado.getCorreo());
        assertTrue(guardado.getActivo());
        assertNotNull(guardado.getFechaCreacion());
        assertEquals(Claves.hashClave("11.111.111-1", "Nueva#2027"), guardado.getClaveHash());
        verify(movimientos).registrar(List.of(registros.get(0).conUsuario(14)));
    }

    @Test
    void registrar_conIdPropioLoRespetaYSiExisteEsConflicto() {
        Usuario conId = usuario(20, "11.111.111-1", "erivas@gmail.com");
        conId.setFechaCreacion(LocalDateTime.of(2026, 1, 1, 0, 0));

        assertEquals(20, servicio.registrar(new RegistroUsuario(conId, "Nueva#2027", null)).getIdUsuario());

        when(repositorio.existsById(21)).thenReturn(true);
        Usuario repetido = usuario(21, "11.111.111-1", "erivas@gmail.com");
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> servicio.registrar(new RegistroUsuario(repetido, "Nueva#2027", null))).getStatusCode().value());
    }

    @Test
    void registrar_rechazaCorreoORutRepetidosYClaveInsegura() {
        when(repositorio.findByCorreoIgnoreCase("crojas@correo.ejemplo")).thenReturn(Optional.of(camila));
        when(repositorio.findByRut("15.834.207-3")).thenReturn(Optional.of(camila));

        assertEquals("Ese correo ya está registrado", rechazoRegistro(usuario(null, "11.111.111-1", "crojas@correo.ejemplo"), "Nueva#2027"));
        assertEquals("Ese RUT ya está registrado", rechazoRegistro(usuario(null, "15.834.207-3", "nuevo@gmail.com"), "Nueva#2027"));
        assertEquals("La contraseña no cumple los 5 requisitos de seguridad", rechazoRegistro(usuario(null, "11.111.111-1", "nuevo@gmail.com"), "12345"));
        verify(repositorio, never()).save(any(Usuario.class));
    }

    @Test
    void registrar_validaLosDatosObligatoriosYElRol() {
        Usuario sinNombres = usuario(null, "11.111.111-1", "nuevo@gmail.com");
        sinNombres.setNombres(" ");
        Usuario rolMalo = usuario(null, "11.111.111-1", "nuevo@gmail.com");
        rolMalo.setRol("JEFE");
        Usuario sinRol = usuario(null, "11.111.111-1", "nuevo@gmail.com");
        sinRol.setRol(null);
        Usuario sinRut = usuario(null, null, "nuevo@gmail.com");
        Usuario sinApellidos = usuario(null, "11.111.111-1", "nuevo@gmail.com");
        sinApellidos.setApellidos(null);
        Usuario sinCorreo = usuario(null, "11.111.111-1", "");
        Usuario admin = usuario(null, "11.111.111-1", "admin@gmail.com");
        admin.setRol("ADMINISTRADOR");

        assertEquals("Faltan los datos del usuario", rechazoRegistro(null, "Nueva#2027"));
        assertEquals("Rol, RUT, nombres, apellidos y correo son obligatorios", rechazoRegistro(sinNombres, "Nueva#2027"));
        assertEquals("Rol, RUT, nombres, apellidos y correo son obligatorios", rechazoRegistro(sinRol, "Nueva#2027"));
        assertEquals("Rol, RUT, nombres, apellidos y correo son obligatorios", rechazoRegistro(sinRut, "Nueva#2027"));
        assertEquals("Rol, RUT, nombres, apellidos y correo son obligatorios", rechazoRegistro(sinApellidos, "Nueva#2027"));
        assertEquals("Rol, RUT, nombres, apellidos y correo son obligatorios", rechazoRegistro(sinCorreo, "Nueva#2027"));
        assertEquals("El rol debe ser USUARIO_FINAL o ADMINISTRADOR", rechazoRegistro(rolMalo, "Nueva#2027"));
        assertEquals("ADMINISTRADOR", servicio.registrar(new RegistroUsuario(admin, "Nueva#2027", null)).getRol());
    }

    private String rechazoRegistro(Usuario usuario, String clave) {
        return assertThrows(ResponseStatusException.class, () -> servicio.registrar(new RegistroUsuario(usuario, clave, null))).getReason();
    }

    @Test
    void actualizar_cambiaLosDatosYMantieneLoQueNoViene() {
        when(repositorio.findByCorreoIgnoreCase("camila.rojas@gmail.com")).thenReturn(Optional.of(camila));
        byte[] fotoAnterior = {9, 9};
        camila.setAvatar(fotoAnterior);
        Usuario datos = usuario(null, "158342073", " camila.rojas@gmail.com ");
        datos.setActivo(null);
        datos.setIdComuna(4);
        datos.setFechaIncorporacion(LocalDate.of(2025, 3, 1));
        datos.setAvisosActivos(false);
        datos.setDiasAnticipacion(5);

        Usuario guardado = servicio.actualizar(1, new ActualizacionUsuario(datos, registros));

        assertEquals("camila.rojas@gmail.com", guardado.getCorreo());
        assertEquals("15.834.207-3", guardado.getRut());
        assertTrue(guardado.getActivo());
        assertEquals(4, guardado.getIdComuna());
        assertFalse(guardado.getAvisosActivos());
        assertArrayEquals(fotoAnterior, guardado.getAvatar());
        verify(movimientos).registrar(List.of(registros.get(0).conUsuario(1)));
    }

    @Test
    void actualizar_puedeDesactivarLaCuentaYCambiarLaFoto() {
        Usuario datos = usuario(null, "15.834.207-3", "crojas@correo.ejemplo");
        datos.setActivo(false);
        datos.setAvatar(new byte[]{1, 2});

        Usuario guardado = servicio.actualizar(1, new ActualizacionUsuario(datos, null));

        assertFalse(guardado.getActivo());
        assertArrayEquals(new byte[]{1, 2}, guardado.getAvatar());
    }

    @Test
    void cambiarAvatar_guardaLaFotoYValidaElTamano() {
        assertArrayEquals(new byte[]{1, 2, 3}, servicio.cambiarAvatar(1, new CambioAvatar(new byte[]{1, 2, 3})).getAvatar());
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> servicio.cambiarAvatar(1, null)).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> servicio.cambiarAvatar(1, new CambioAvatar(null))).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class, () -> servicio.cambiarAvatar(1, new CambioAvatar(new byte[0]))).getStatusCode().value());
        assertEquals(413, assertThrows(ResponseStatusException.class,
                () -> servicio.cambiarAvatar(1, new CambioAvatar(new byte[2 * 1024 * 1024 + 1]))).getStatusCode().value());
    }

    @Test
    void cambiarClave_conLaClaveActualCorrectaGuardaLaNueva() {
        Usuario guardado = servicio.cambiarClave(1, new CambioClave("Pago#2026", "Nueva#2027", registros));

        assertEquals(Claves.hashClave("15.834.207-3", "Nueva#2027"), guardado.getClaveHash());
        verify(movimientos).registrar(List.of(registros.get(0).conUsuario(1)));
    }

    @Test
    void cambiarClave_sinClaveActualLaCambiaElAdministrador() {
        Usuario guardado = servicio.cambiarClave(1, new CambioClave(null, "Nueva#2027", null));

        assertEquals(Claves.hashClave("15.834.207-3", "Nueva#2027"), guardado.getClaveHash());
    }

    @Test
    void cambiarClave_rechazaClaveActualMalaRepetidaOInsegura() {
        assertEquals(401, assertThrows(ResponseStatusException.class,
                () -> servicio.cambiarClave(1, new CambioClave("Otra#2026", "Nueva#2027", null))).getStatusCode().value());
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> servicio.cambiarClave(1, new CambioClave("Pago#2026", "Pago#2026", null))).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> servicio.cambiarClave(1, new CambioClave("Pago#2026", "corta", null))).getStatusCode().value());
        verify(repositorio, never()).save(any(Usuario.class));
    }
}
