package com.pagoflex.compromisos.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import feign.FeignException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

class ConfigTest {

    private DataSource dataSource;
    private JdbcTemplate jdbcTemplate;
    private Statement sentencia;
    private DatosIniciales datosIniciales;

    @BeforeEach
    void preparar() throws SQLException {
        dataSource = mock(DataSource.class);
        jdbcTemplate = mock(JdbcTemplate.class);
        Connection conexion = mock(Connection.class);
        sentencia = mock(Statement.class);
        when(dataSource.getConnection()).thenReturn(conexion);
        when(conexion.createStatement()).thenReturn(sentencia);
        when(sentencia.getUpdateCount()).thenReturn(-1);
        datosIniciales = new DatosIniciales(dataSource, jdbcTemplate);
    }

    @Test
    void alIniciar_conLaBaseVaciaCargaLosDatosDePrueba() throws SQLException {
        when(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM empresa_cliente", Integer.class)).thenReturn(0);

        datosIniciales.run();

        verify(sentencia, atLeastOnce()).execute(anyString());
    }

    @Test
    void alIniciar_conDatosNoCargaNada() throws SQLException {
        when(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM empresa_cliente", Integer.class)).thenReturn(5);

        datosIniciales.run();

        verify(dataSource, never()).getConnection();
    }

    @Test
    void restablecer_borraLasTablasYVuelveACargar() throws SQLException {
        datosIniciales.restablecer();

        verify(jdbcTemplate).execute("DELETE FROM historial_recomendacion");
        verify(jdbcTemplate).execute("DELETE FROM rubro");
        verify(sentencia, atLeastOnce()).execute(anyString());
    }

    @Test
    void manejadorErrores_devuelveElEstadoYElMensaje() {
        ManejadorErrores manejador = new ManejadorErrores();

        ResponseEntity<Map<String, String>> conMensaje = manejador.errorConEstado(new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe"));
        ResponseEntity<Map<String, String>> sinMensaje = manejador.errorConEstado(new ResponseStatusException(HttpStatus.CONFLICT));

        assertEquals(404, conMensaje.getStatusCode().value());
        assertEquals("No existe", conMensaje.getBody().get("error"));
        assertEquals(409, sinMensaje.getStatusCode().value());
        assertEquals("No se pudo completar la solicitud", sinMensaje.getBody().get("error"));
    }

    @Test
    void manejadorErrores_siOtroMicroservicioFallaRespondeServicioNoDisponible() {
        ResponseEntity<Map<String, String>> respuesta = new ManejadorErrores().servicioNoDisponible(mock(FeignException.class));

        assertEquals(503, respuesta.getStatusCode().value());
        assertEquals("No se pudo comunicar con otro microservicio de PagoFlex", respuesta.getBody().get("error"));
    }
}
