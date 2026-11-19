package com.pagoflex.usuarios.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pagoflex.usuarios.dto.ActualizacionUsuario;
import com.pagoflex.usuarios.dto.CambioAvatar;
import com.pagoflex.usuarios.dto.CambioClave;
import com.pagoflex.usuarios.dto.CodigoCreado;
import com.pagoflex.usuarios.dto.Credenciales;
import com.pagoflex.usuarios.dto.RecuperacionClave;
import com.pagoflex.usuarios.dto.RegistroUsuario;
import com.pagoflex.usuarios.dto.ResultadoVerificacion;
import com.pagoflex.usuarios.dto.SolicitudCodigo;
import com.pagoflex.usuarios.dto.VerificacionCodigo;
import com.pagoflex.usuarios.model.Comuna;
import com.pagoflex.usuarios.model.Reconocimiento;
import com.pagoflex.usuarios.model.Usuario;
import com.pagoflex.usuarios.model.UsuarioReconocimiento;
import com.pagoflex.usuarios.service.CatalogoService;
import com.pagoflex.usuarios.service.RecuperacionService;
import com.pagoflex.usuarios.service.UsuarioService;
import java.util.List;
import org.junit.jupiter.api.Test;

class ControladoresTest {

    @Test
    void usuarios_cadaRutaUsaElServicio() {
        UsuarioService servicio = mock(UsuarioService.class);
        UsuarioController controlador = new UsuarioController(servicio);
        Usuario usuario = new Usuario();
        Credenciales credenciales = new Credenciales("crojas@correo.ejemplo", "Pago#2026");
        RegistroUsuario registro = new RegistroUsuario(usuario, "Pago#2026", List.of());
        ActualizacionUsuario actualizacion = new ActualizacionUsuario(usuario, List.of());
        CambioAvatar avatar = new CambioAvatar(new byte[]{1});
        CambioClave clave = new CambioClave("Pago#2026", "Nueva#2027", List.of());
        when(servicio.listar()).thenReturn(List.of(usuario));
        when(servicio.obtener(1)).thenReturn(usuario);
        when(servicio.iniciarSesion(credenciales)).thenReturn(usuario);
        when(servicio.registrar(registro)).thenReturn(usuario);
        when(servicio.actualizar(1, actualizacion)).thenReturn(usuario);
        when(servicio.cambiarAvatar(1, avatar)).thenReturn(usuario);
        when(servicio.cambiarClave(1, clave)).thenReturn(usuario);

        assertEquals(List.of(usuario), controlador.listar());
        assertEquals(usuario, controlador.obtener(1));
        assertEquals(usuario, controlador.iniciarSesion(credenciales));
        assertEquals(usuario, controlador.registrar(registro));
        assertEquals(usuario, controlador.actualizar(1, actualizacion));
        assertEquals(usuario, controlador.cambiarAvatar(1, avatar));
        assertEquals(usuario, controlador.cambiarClave(1, clave));
    }

    @Test
    void catalogo_cadaRutaUsaElServicio() {
        CatalogoService servicio = mock(CatalogoService.class);
        CatalogoController controlador = new CatalogoController(servicio);
        List<Comuna> comunas = List.of(new Comuna());
        List<Reconocimiento> reconocimientos = List.of(new Reconocimiento());
        List<UsuarioReconocimiento> obtenidos = List.of(new UsuarioReconocimiento());
        when(servicio.comunas()).thenReturn(comunas);
        when(servicio.reconocimientos()).thenReturn(reconocimientos);
        when(servicio.obtenidos()).thenReturn(obtenidos);
        when(servicio.registrarObtenidos(obtenidos)).thenReturn(obtenidos);

        assertEquals(comunas, controlador.comunas());
        assertEquals(reconocimientos, controlador.reconocimientos());
        assertEquals(obtenidos, controlador.obtenidos());
        assertEquals(obtenidos, controlador.registrarObtenidos(obtenidos));
    }

    @Test
    void recuperacion_cadaRutaUsaElServicio() {
        RecuperacionService servicio = mock(RecuperacionService.class);
        RecuperacionController controlador = new RecuperacionController(servicio);
        SolicitudCodigo solicitud = new SolicitudCodigo(1, "123456", null);
        VerificacionCodigo verificacion = new VerificacionCodigo(1, "123456", null);
        RecuperacionClave recuperacion = new RecuperacionClave(1, "123456", "Nueva#2027", null, List.of());
        CodigoCreado creado = new CodigoCreado(5, null);
        ResultadoVerificacion correcto = new ResultadoVerificacion("CORRECTO", 3);
        when(servicio.solicitar(solicitud)).thenReturn(creado);
        when(servicio.verificar(verificacion)).thenReturn(correcto);
        when(servicio.recuperarClave(recuperacion)).thenReturn(correcto);

        assertEquals(creado, controlador.solicitar(solicitud));
        assertEquals(correcto, controlador.verificar(verificacion));
        assertEquals(correcto, controlador.recuperarClave(recuperacion));
    }
}
