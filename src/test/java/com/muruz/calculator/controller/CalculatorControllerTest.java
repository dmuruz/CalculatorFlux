package com.muruz.calculator.controller;

import com.muruz.calculator.config.CalculatorConfig;
import com.muruz.calculator.model.FunctionConfig;
import com.muruz.calculator.service.CalculationService;
import com.muruz.calculator.service.executor.FunctionExecutorFactory;
import com.muruz.calculator.service.executor.JavaScriptExecutor;
import com.muruz.calculator.service.formatter.FormatterFactory;
import com.muruz.calculator.service.formatter.OrderedFormatter;
import com.muruz.calculator.service.formatter.UnorderedFormatter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

@WebFluxTest(CalculatorController.class)
class CalculatorControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public FunctionConfig functionConfig() {
            return new FunctionConfig(
                    "function(x) { return x * x; }",
                    "function(x) { return x + 10; }",
                    10
            );
        }

        @Bean
        public JavaScriptExecutor javaScriptExecutor() {
            return new JavaScriptExecutor();
        }

        @Bean
        public FunctionExecutorFactory functionExecutorFactory(JavaScriptExecutor executor) {
            return new FunctionExecutorFactory(List.of(executor));
        }

        @Bean
        public OrderedFormatter orderedFormatter() {
            return new OrderedFormatter();
        }

        @Bean
        public UnorderedFormatter unorderedFormatter() {
            return new UnorderedFormatter();
        }

        @Bean
        public FormatterFactory formatterFactory(OrderedFormatter ordered, UnorderedFormatter unordered) {
            return new FormatterFactory(List.of(ordered, unordered));
        }

        @Bean
        public CalculationService calculationService(
                FunctionConfig config,
                FunctionExecutorFactory executorFactory,
                FormatterFactory formatterFactory
        ) {
            return new CalculationService(config, executorFactory, formatterFactory);
        }

        @Bean
        public CalculatorConfig calculatorConfig() {
            CalculatorConfig config = new CalculatorConfig();
            config.setMaxIterations(100000);
            config.setMaxBufferSize(1000);
            return config;
        }
    }

    @Test
    void testCalculateEndpoint() {
        webTestClient.get()
                .uri("/api/calculate?count=5&ordered=false")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .expectBodyList(String.class)
                .hasSize(10); // 5 iterations * 2 functions
    }

    @Test
    void testCalculateWithOrderedTrue() {
        webTestClient.get()
                .uri("/api/calculate?count=3&ordered=true")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(String.class)
                .hasSize(3); // 3 iterations, synchronized
    }

    @Test
    void testCalculateWithInvalidCount() {
        webTestClient.get()
                .uri("/api/calculate?count=0&ordered=false")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    void testCalculateWithMissingCount() {
        webTestClient.get()
                .uri("/api/calculate?ordered=false")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    void testCalculateDefaultOrdered() {
        webTestClient.get()
                .uri("/api/calculate?count=2")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(String.class)
                .hasSize(4); // 2 iterations * 2 functions (unordered by default)
    }
}
