package com.pagoflex.compromisos.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AlmacenArchivos {

    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[A-Za-z0-9_-]+\\.jpg");

    private final Path carpeta;

    public AlmacenArchivos(@Value("${pagoflex.archivos.carpeta}") String carpeta) {
        this.carpeta = Path.of(carpeta);
    }

    public String guardar(String prefijo, byte[] contenido) {
        String nombre = prefijo + "-" + System.currentTimeMillis() + ".jpg";
        try {
            Files.createDirectories(carpeta);
            Files.write(carpeta.resolve(nombre), contenido);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la foto en el servidor");
        }
        return nombre;
    }

    public byte[] leer(String nombre) {
        Path archivo = validado(nombre);
        if (archivo == null || !Files.isRegularFile(archivo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la foto " + nombre);
        }
        try {
            return Files.readAllBytes(archivo);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo leer la foto");
        }
    }

    public void eliminar(String nombre) {
        Path archivo = validado(nombre);
        if (archivo == null) {
            return;
        }
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException e) {
            return;
        }
    }

    public static String nombreDe(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        return url.substring(url.lastIndexOf('/') + 1);
    }

    private Path validado(String nombre) {
        if (nombre == null || !NOMBRE_VALIDO.matcher(nombre).matches()) {
            return null;
        }
        return carpeta.resolve(nombre);
    }
}
