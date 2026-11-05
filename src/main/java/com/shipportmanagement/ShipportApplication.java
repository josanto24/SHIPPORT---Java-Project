package com.shipportmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Starts the Spring Boot backend for the SHIPPORT application.
 */
@SpringBootApplication
public class ShipportApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(ShipportApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(ShipportApplication.class, args);
    }
}
