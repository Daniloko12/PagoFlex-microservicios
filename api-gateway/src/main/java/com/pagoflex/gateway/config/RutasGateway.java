package com.pagoflex.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RutasGateway {

    @Bean
    public RouteLocator rutas(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("ms-usuarios", ruta -> ruta
                        .path("/api/usuarios/**", "/api/comunas/**", "/api/reconocimientos/**",
                                "/api/recuperacion/**", "/api/admin/usuarios/**", "/api/archivos/avatares/**")
                        .uri("lb://ms-usuarios"))
                .route("ms-compromisos", ruta -> ruta
                        .path("/api/empresas/**", "/api/rubros/**", "/api/compromisos/**", "/api/anulaciones/**",
                                "/api/reportes/**", "/api/recomendaciones/**", "/api/admin/compromisos/**", "/api/archivos/boletas/**")
                        .uri("lb://ms-compromisos"))
                .route("ms-pagos", ruta -> ruta
                        .path("/api/pagos/**", "/api/tarjetas/**", "/api/admin/pagos/**")
                        .uri("lb://ms-pagos"))
                .route("ms-movimientos", ruta -> ruta
                        .path("/api/movimientos/**", "/api/admin/movimientos/**")
                        .uri("lb://ms-movimientos"))
                .build();
    }
}
