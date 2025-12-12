package com.operation.log.service;

public interface IFunctionService {
    String execute(String functionName, Object... args);

    boolean isBeforeFunction(String functionName);
}
