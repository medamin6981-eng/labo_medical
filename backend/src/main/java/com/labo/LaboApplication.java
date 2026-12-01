package com.labo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LaboApplication {

    public static void main(String[] args) {
        SpringApplication.run(LaboApplication.class, args);
    }
}
