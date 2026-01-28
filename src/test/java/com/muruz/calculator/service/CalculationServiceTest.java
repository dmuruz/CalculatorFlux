package com.muruz.calculator.service;

import com.muruz.calculator.model.FunctionConfig;
import com.muruz.calculator.service.executor.FunctionExecutorFactory;
import com.muruz.calculator.service.executor.JavaScriptExecutor;
import com.muruz.calculator.service.formatter.FormatterFactory;
import com.muruz.calculator.service.formatter.OrderedFormatter;
import com.muruz.calculator.service.formatter.UnorderedFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalculationServiceTest {

    private CalculationService calculationService;
    private FunctionConfig functionConfig;

    @BeforeEach
    void setUp() {
        functionConfig = new FunctionConfig(
                "function(x) { return x * x; }",
                "function(x) { return x + 10; }",
                10
        );

        JavaScriptExecutor jsExecutor = new JavaScriptExecutor();
        FunctionExecutorFactory executorFactory = new FunctionExecutorFactory(List.of(jsExecutor));

        OrderedFormatter orderedFormatter = new OrderedFormatter();
        UnorderedFormatter unorderedFormatter = new UnorderedFormatter();
        FormatterFactory formatterFactory = new FormatterFactory(List.of(orderedFormatter, unorderedFormatter));

        calculationService = new CalculationService(functionConfig, executorFactory, formatterFactory);
    }

    @Test
    void testUnorderedCalculation() {
        Flux<String> result = calculationService.calculate(5, false);

        StepVerifier.create(result)
                .expectNextCount(10) // 5 iterations * 2 functions = 10 lines
                .verifyComplete();
    }

    @Test
    void testOrderedCalculation() {
        Flux<String> result = calculationService.calculate(5, true);

        StepVerifier.create(result)
                .expectNextCount(5) // 5 iterations, synchronized output
                .verifyComplete();
    }

    @Test
    void testOrderedOutputFormat() {
        Flux<String> result = calculationService.calculate(3, true);

        StepVerifier.create(result.take(1))
                .assertNext(line -> {
                    String[] parts = line.split(",");
                    assertEquals(7, parts.length); // iteration,result1,time1,buf1,result2,time2,buf2
                    assertEquals("0", parts[0]); // First iteration
                    assertEquals("0.0", parts[1]); // 0*0 = 0
                    assertEquals("10.0", parts[4]); // 0+10 = 10
                })
                .verifyComplete();
    }

    @Test
    void testUnorderedOutputFormat() {
        Flux<String> result = calculationService.calculate(2, false);

        StepVerifier.create(result.take(1))
                .assertNext(line -> {
                    String[] parts = line.split(",");
                    assertEquals(4, parts.length); // iteration,function,result,time
                    assertTrue(parts[1].equals("1") || parts[1].equals("2")); // Function number
                })
                .verifyComplete();
    }

    @Test
    void testCalculationWithErrors() {
        FunctionConfig errorConfig = new FunctionConfig(
                "function(x) { if (x === 2) throw new Error('Test error'); return x * x; }",
                "function(x) { return x + 10; }",
                10
        );

        JavaScriptExecutor jsExecutor = new JavaScriptExecutor();
        FunctionExecutorFactory executorFactory = new FunctionExecutorFactory(List.of(jsExecutor));

        OrderedFormatter orderedFormatter = new OrderedFormatter();
        UnorderedFormatter unorderedFormatter = new UnorderedFormatter();
        FormatterFactory formatterFactory = new FormatterFactory(List.of(orderedFormatter, unorderedFormatter));

        CalculationService errorService = new CalculationService(errorConfig, executorFactory, formatterFactory);

        Flux<String> result = errorService.calculate(4, false);

        StepVerifier.create(result)
                .assertNext(line -> {
                    // Should contain error for iteration 2
                    if (line.startsWith("2,1,")) {
                        assertTrue(line.contains("error:"));
                    }
                })
                .expectNextCount(7) // 4 iterations * 2 functions = 8, but checking more
                .verifyComplete();
    }

    @Test
    void testHighIterationCount() {
        Flux<String> result = calculationService.calculate(1000, false);

        StepVerifier.create(result)
                .expectNextCount(2000) // 1000 iterations * 2 functions
                .verifyComplete();
    }

    @Test
    void testInterval() {
        long startTime = System.currentTimeMillis();

        Flux<String> result = calculationService.calculate(3, false);

        StepVerifier.create(result)
                .expectNextCount(6)
                .verifyComplete();

        long duration = System.currentTimeMillis() - startTime;

        // Should take at least 2 intervals (3 iterations * interval, minus first which is immediate)
        assertTrue(duration >= 20, "Duration should respect interval timing");
    }
}
