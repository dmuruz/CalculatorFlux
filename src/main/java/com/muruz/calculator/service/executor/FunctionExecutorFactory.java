package com.muruz.calculator.service.executor;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FunctionExecutorFactory {

    private final List<FunctionExecutor> executors;

    public FunctionExecutor getExecutor(String functionCode) {
        return executors.stream()
                .filter(executor -> executor.supports(functionCode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No executor found for function: " + functionCode));
    }
}
