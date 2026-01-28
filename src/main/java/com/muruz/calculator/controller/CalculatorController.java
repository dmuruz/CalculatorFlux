package com.muruz.calculator.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.muruz.calculator.config.CalculatorConfig;
import com.muruz.calculator.service.CalculationService;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class CalculatorController {

    private final CalculationService calculationService;
    private final CalculatorConfig config;

    @GetMapping(value = "/calculate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> calculate(
            @RequestParam @Min(1) @Max(100000) int count,
            @RequestParam(defaultValue = "false") boolean ordered
    ) {
        log.info("Received calculation request: count={}, ordered={}", count, ordered);

        if (count > config.getMaxIterations()) {
            return Flux.error(new IllegalArgumentException(
                    "Count exceeds maximum allowed: " + config.getMaxIterations()));
        }

        return calculationService.calculate(count, ordered)
                .doOnComplete(() -> log.info("Calculation completed"))
                .doOnError(e -> log.error("Calculation error: {}", e.getMessage()));
    }
}
