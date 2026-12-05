package com.pagoflex.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class AlmacenArchivosTest {

    private Path carpeta;
    private AlmacenArchivos almacen;

    @BeforeEach
    void preparar() throws IOException {
        carpeta = Files.createTempDirectory("avatares").resolve("fotos");
        almacen = new AlmacenArchivos(carpeta.toString());
    }

    @Test
    void guardar_escribeLaFotoEnLaCarpetaYDevuelveSuNombre() {
        String nombre = almacen.guardar("usuario-1", new byte[]{1, 2, 3});

        assertTrue(nombre.startsWith("usuario-1-") && nombre.endsWith(".jpg"));
        assertTrue(Files.exists(carpeta.resolve(nombre)));
        assertArrayEquals(new byte[]{1, 2, 3}, almacen.leer(nombre));
    }

    @Test
    void leer_unaFotoQueNoExisteOConNombrePeligrosoEs404() {
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> almacen.leer("usuario-9-1.jpg")).getStatusCode().value());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> almacen.leer("../datos.sql")).getStatusCode().value());
        assertEquals(404, assertThrows(ResponseStatusException.class, () -> almacen.leer(null)).getStatusCode().value());
    }

    @Test
    void eliminar_borraLaFotoEIgnoraNombresInvalidos() {
        String nombre = almacen.guardar("usuario-1", new byte[]{1});

        almacen.eliminar(nombre);
        almacen.eliminar(null);
        almacen.eliminar("../datos.sql");

        assertFalse(Files.exists(carpeta.resolve(nombre)));
    }

    @Test
    void guardar_siNoPuedeEscribirResponde500() throws IOException {
        Path archivo = Files.createTempFile("ocupado", ".txt");
        AlmacenArchivos conArchivoComoCarpeta = new AlmacenArchivos(archivo.toString());

        assertEquals(500, assertThrows(ResponseStatusException.class,
                () -> conArchivoComoCarpeta.guardar("usuario-1", new byte[]{1})).getStatusCode().value());
    }

    @Test
    void nombreDe_tomaLaUltimaParteDeLaUrl() {
        assertEquals("usuario-1-5.jpg", AlmacenArchivos.nombreDe("/api/archivos/avatares/usuario-1-5.jpg"));
        assertNull(AlmacenArchivos.nombreDe(null));
        assertNull(AlmacenArchivos.nombreDe(" "));
    }
}
