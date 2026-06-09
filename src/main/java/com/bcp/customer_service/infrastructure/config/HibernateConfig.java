package com.bcp.customer_service.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Configuración de JPA/Hibernate.
 * Habilita los repositorios JPA en el paquete de persistencia.
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.bcp.customer_service.infrastructure.adapter.out.persistence")
public class HibernateConfig {
    // La configuración de Hibernate se obtiene desde application.properties
    // spring.jpa.hibernate.ddl-auto=update asegura que las tablas se crean/actualizan
}


