package com.pagoflex.compromisos.client;

import com.pagoflex.compromisos.dto.MovimientoDto;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-movimientos")
public interface MovimientosFeign {

    @PostMapping("/api/movimientos")
    void registrar(@RequestBody List<MovimientoDto> movimientos);
}
