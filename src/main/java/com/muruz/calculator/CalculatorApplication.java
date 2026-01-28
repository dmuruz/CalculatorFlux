package com.muruz.calculator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CalculatorApplication {
    static void main(String[] args) {
        SpringApplication.run(CalculatorApplication.class, args);
    }
}
