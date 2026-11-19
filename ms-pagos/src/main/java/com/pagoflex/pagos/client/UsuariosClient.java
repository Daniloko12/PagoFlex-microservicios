package com.pagoflex.pagos.client;

import com.pagoflex.pagos.dto.ReconocimientoObtenidoDto;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class UsuariosClient {

    private final UsuariosFeign feign;

    public UsuariosClient(UsuariosFeign feign) {
        this.feign = feign;
    }

    public void registrarReconocimientos(List<ReconocimientoObtenidoDto> reconocimientos) {
        if (reconocimientos == null || reconocimientos.isEmpty()) {
            return;
        }
        feign.registrarReconocimientos(reconocimientos);
    }
}
