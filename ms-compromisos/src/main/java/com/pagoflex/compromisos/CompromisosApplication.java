package com.pagoflex.compromisos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class CompromisosApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompromisosApplication.class, args);
    }
}
