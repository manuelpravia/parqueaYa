package com.pe.parqueaya.infrastructure.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.pe.parqueaya.application.service.ParqueoService;
import com.pe.parqueaya.domain.port.out.ParqueoRepositoryPort;
import com.pe.parqueaya.infrastructure.adapter.out.persistence.InMemoryParqueoRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Configuration
@EnableConfigurationProperties(ParqueaYaProperties.class)
public class BeanConfig {

    @Bean
    public Clock reloj(ParqueaYaProperties propiedades) {
        if (propiedades.horaActual() == null || propiedades.horaActual().isBlank()) {
            return Clock.systemDefaultZone();
        }
        ZoneId zona = ZoneId.systemDefault();
        return Clock.fixed(LocalDateTime.parse(propiedades.horaActual()).atZone(zona).toInstant(), zona);
    }

    @Bean
    public ParqueoRepositoryPort parqueoRepositoryPort() {
        return new InMemoryParqueoRepository();
    }

    @Bean
    public ParqueoService parqueoService(ParqueoRepositoryPort parqueoRepositoryPort, Clock reloj) {
        return new ParqueoService(parqueoRepositoryPort, reloj);
    }
}
