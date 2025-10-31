package com.example.dynamiccalc;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.r2dbc.core.DatabaseClient;

@SpringBootApplication(scanBasePackages = "com.example.dynamiccalc")
public class DynamicCalcApplication {
    public static void main(String[] args) {
        SpringApplication.run(DynamicCalcApplication.class, args);
    }

    /*@Bean
    public ApplicationRunner initializeDatabase(DatabaseClient client) {
        return args -> client.sql("""
        CREATE TABLE IF NOT EXISTS call_history (
                                     id SERIAL PRIMARY KEY,
                                     endpoint VARCHAR(255),
                                     parameters TEXT,
                                     response TEXT,
                                     error TEXT,
                                     timestamp TIMESTAMP
                                 );
    """)
                .then()
                .doOnSuccess(unused -> System.out.println("Tabla 'call_history' creada o ya existía."))
                .doOnError(error -> System.err.println("Error al crear la tabla: " + error.getMessage()))
                .subscribe();
    }*/
}