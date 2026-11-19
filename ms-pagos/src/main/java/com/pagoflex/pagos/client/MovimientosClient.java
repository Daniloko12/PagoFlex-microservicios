package com.pagoflex.pagos.client;

import com.pagoflex.pagos.dto.MovimientoDto;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MovimientosClient {

    private final MovimientosFeign feign;

    public MovimientosClient(MovimientosFeign feign) {
        this.feign = feign;
    }

    public void registrar(List<MovimientoDto> movimientos) {
        if (movimientos == null || movimientos.isEmpty()) {
            return;
        }
        feign.registrar(movimientos);
    }
}
