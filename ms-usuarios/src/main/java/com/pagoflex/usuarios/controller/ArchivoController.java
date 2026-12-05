package com.pagoflex.usuarios.controller;

import com.pagoflex.usuarios.service.AlmacenArchivos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/archivos/avatares")
@Tag(name = "Archivos", description = "Fotos de perfil guardadas en el servidor")
public class ArchivoController {

    private final AlmacenArchivos archivos;

    public ArchivoController(AlmacenArchivos archivos) {
        this.archivos = archivos;
    }

    @GetMapping(value = "/{nombre}", produces = MediaType.IMAGE_JPEG_VALUE)
    @Operation(summary = "Devuelve una foto de perfil guardada en el servidor")
    public byte[] avatar(@PathVariable("nombre") String nombre) {
        return archivos.leer(nombre);
    }
}
