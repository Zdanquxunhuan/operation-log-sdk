package com.operation.log.service.impl;

import com.operation.log.service.IParseFunction;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ParseFunctionFactory {
    private Map<String, IParseFunction> functionMap;
    public ParseFunctionFactory(List<IParseFunction> parseFunctions) {
        functionMap = new HashMap<>();
        if (CollectionUtils.isEmpty(parseFunctions)) return;
        for (IParseFunction f : parseFunctions) {
            if (StringUtils.hasText(f.functionName())) functionMap.put(f.functionName(), f);
        }
    }
    public boolean isBeforeFunction(String functionName) {
        IParseFunction func = functionMap.get(functionName);
        return func != null && func.executeBefore();
    }
    public IParseFunction getFunction(String functionName) { return functionMap.get(functionName); }
}
