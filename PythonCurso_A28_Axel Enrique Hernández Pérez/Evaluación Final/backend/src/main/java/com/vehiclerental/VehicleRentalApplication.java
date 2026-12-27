package com.vehiclerental;

import com.vehiclerental.config.AppRentalProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Punto de entrada principal del backend del Sistema de Renta de Vehiculos.
 */
@SpringBootApplication
@EnableConfigurationProperties(AppRentalProperties.class)
public class VehicleRentalApplication {

    public static void main(String[] args) {
        SpringApplication.run(VehicleRentalApplication.class, args);
    }
}
