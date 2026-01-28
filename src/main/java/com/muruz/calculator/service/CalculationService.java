package com.muruz.calculator.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.muruz.calculator.model.CalculationResult;
import com.muruz.calculator.model.FunctionConfig;
import com.muruz.calculator.service.executor.FunctionExecutor;
import com.muruz.calculator.service.executor.FunctionExecutorFactory;
import com.muruz.calculator.service.formatter.FormatterFactory;
import com.muruz.calculator.service.formatter.OutputFormatter;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class CalculationService {

    private final FunctionConfig functionConfig;
    private final FunctionExecutorFactory executorFactory;
    private final FormatterFactory formatterFactory;
    public Flux<String> calculate(int count, boolean ordered) {
        log.info("Starting calculation: count={}, ordered={}", count, ordered);

        FunctionExecutor executor1 = executorFactory.getExecutor(functionConfig.function1());
        FunctionExecutor executor2 = executorFactory.getExecutor(functionConfig.function2());

        AtomicInteger buffer1Counter = new AtomicInteger(0);
        AtomicInteger buffer2Counter = new AtomicInteger(0);

        Flux<CalculationResult> function1Results = createFunctionFlux(
                executor1, functionConfig.function1(), 1, count,
                buffer1Counter, buffer2Counter, ordered
        );

        Flux<CalculationResult> function2Results = createFunctionFlux(
                executor2, functionConfig.function2(), 2, count,
                buffer1Counter, buffer2Counter, ordered
        );

        OutputFormatter formatter = formatterFactory.getFormatter(ordered);
        return formatter.format(function1Results, function2Results);
    }

    private Flux<CalculationResult> createFunctionFlux(
            FunctionExecutor executor,
            String functionCode,
            int functionNumber,
            int count,
            AtomicInteger buffer1Counter,
            AtomicInteger buffer2Counter,
            boolean ordered
    ) {
        return Flux.range(0, count)
                .delayElements(Duration.ofMillis(functionConfig.interval()))
                .flatMap(iteration -> executeFunction(
                        executor, functionCode, functionNumber, iteration,
                        buffer1Counter, buffer2Counter, ordered
                ), 1) // Concurrency of 1 to maintain order if needed
                .subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<CalculationResult> executeFunction(
            FunctionExecutor executor,
            String functionCode,
            int functionNumber,
            int iteration,
            AtomicInteger buffer1Counter,
            AtomicInteger buffer2Counter,
            boolean ordered
    ) {
        return Mono.fromCallable(() -> {
            long startTime = System.currentTimeMillis();

            int currentBuffer = functionNumber == 1 ?
                    buffer1Counter.incrementAndGet() :
                    buffer2Counter.incrementAndGet();

            try {
                double result = executor.execute(functionCode, iteration);
                long executionTime = System.currentTimeMillis() - startTime;

                int otherBuffer = functionNumber == 1 ?
                        buffer2Counter.get() :
                        buffer1Counter.get();

                int bufferedCount = ordered ? Math.max(0, currentBuffer - otherBuffer) : 0;

                return CalculationResult.success(
                        iteration, functionNumber, result, executionTime, bufferedCount
                );
            } catch (Exception e) {
                log.error("Function {} execution error at iteration {}: {}",
                        functionNumber, iteration, e.getMessage());
                return CalculationResult.error(iteration, functionNumber, e.getMessage());
            } finally {
                if (functionNumber == 1) {
                    buffer1Counter.decrementAndGet();
                } else {
                    buffer2Counter.decrementAndGet();
                }
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
