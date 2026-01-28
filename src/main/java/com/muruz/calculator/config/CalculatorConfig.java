package com.muruz.calculator.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import com.muruz.calculator.model.FunctionConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;

@Slf4j
@Configuration
@ConfigurationProperties(prefix = "calculator")
@Data
public class CalculatorConfig {
    private String configFile;
    private int maxIterations = 100000;
    private int maxBufferSize = 1000;

    @Bean
    public FunctionConfig functionConfig(ResourceLoader resourceLoader, ObjectMapper objectMapper) throws IOException {
        log.info("Loading calculator configuration from: {}", configFile);
        Resource resource = resourceLoader.getResource(configFile);
        FunctionConfig config = objectMapper.readValue(resource.getInputStream(), FunctionConfig.class);
        log.info("Configuration loaded: interval={}ms", config.interval());
        return config;
    }
}