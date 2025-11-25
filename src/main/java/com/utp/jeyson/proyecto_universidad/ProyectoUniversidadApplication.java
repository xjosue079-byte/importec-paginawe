package com.utp.jeyson.proyecto_universidad;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProyectoUniversidadApplication {

    public static void main(String[] args) {
        System.out.println("⏳ Iniciando Spring Boot...");
        SpringApplication.run(ProyectoUniversidadApplication.class, args);
        System.out.println("✅ Proyecto ejecutándose en http://localhost:8080");
    }
}
