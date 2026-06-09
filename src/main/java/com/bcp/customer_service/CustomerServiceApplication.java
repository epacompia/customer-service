package com.bcp.customer_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * BCP Digital Transfers Platform — Customer Service
 * Arquitectura: Hexagonal | Stack: Java 17 + Spring WebFlux + JPA
 *
 * JPA + Hibernate: Acceso a datos MySQL con wrappers reactivos
 * WebFlux: Endpoints reactivos
 */
@SpringBootApplication
public class CustomerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerServiceApplication.class, args);
	}

}
