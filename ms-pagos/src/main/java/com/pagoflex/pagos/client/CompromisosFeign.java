package com.pagoflex.pagos.client;

import com.pagoflex.pagos.dto.ActualizacionCompromisosDto;
import com.pagoflex.pagos.dto.CompromisoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-compromisos")
public interface CompromisosFeign {

    @GetMapping("/api/compromisos/{id}")
    CompromisoDto obtener(@PathVariable("id") Integer idCompromiso);

    @PutMapping("/api/compromisos")
    void actualizar(@RequestBody ActualizacionCompromisosDto actualizacion);
}
