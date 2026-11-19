package com.pagoflex.pagos.client;

import com.pagoflex.pagos.dto.ActualizacionCompromisosDto;
import com.pagoflex.pagos.dto.CompromisoDto;
import feign.FeignException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CompromisosClient {

    private final CompromisosFeign feign;

    public CompromisosClient(CompromisosFeign feign) {
        this.feign = feign;
    }

    public CompromisoDto obtener(Integer idCompromiso) {
        try {
            return feign.obtener(idCompromiso);
        } catch (FeignException.NotFound error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe el compromiso " + idCompromiso);
        }
    }

    public void actualizar(List<CompromisoDto> compromisos) {
        if (compromisos.isEmpty()) {
            return;
        }
        feign.actualizar(new ActualizacionCompromisosDto(compromisos, List.of()));
    }
}
