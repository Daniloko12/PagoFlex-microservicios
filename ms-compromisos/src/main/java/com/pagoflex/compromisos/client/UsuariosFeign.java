package com.pagoflex.compromisos.client;

import com.pagoflex.compromisos.dto.ReconocimientoObtenidoDto;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-usuarios")
public interface UsuariosFeign {

    @PostMapping("/api/reconocimientos/obtenidos")
    void registrarReconocimientos(@RequestBody List<ReconocimientoObtenidoDto> reconocimientos);
}
