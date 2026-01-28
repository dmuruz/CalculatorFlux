package com.muruz.calculator.service.executor;

public interface FunctionExecutor {

    double execute(String functionCode, int parameter) throws Exception;

    boolean supports(String functionCode);
}
