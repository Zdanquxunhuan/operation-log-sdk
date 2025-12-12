package com.operation.log.service.impl;

import com.operation.log.context.LogRecordContext;
import com.operation.log.service.IFunctionService;
import com.operation.log.service.IParseFunction;

import java.util.Map;

public class DefaultFunctionServiceImpl implements IFunctionService {

    private final ParseFunctionFactory parseFunctionFactory;

    public DefaultFunctionServiceImpl(ParseFunctionFactory parseFunctionFactory) {
        this.parseFunctionFactory = parseFunctionFactory;
    }

    @Override
    public boolean isBeforeFunction(String functionName) {
        return parseFunctionFactory.isBeforeFunction(functionName);
    }

    @Override
    public String execute(String functionName, Object... args) {
        IParseFunction function = parseFunctionFactory.getFunction(functionName);
        if (function == null) {
            return null;
        }

        // =========================================================
        // 【关键修复】这块逻辑必须有！
        // 作用：拦截器在 Before 阶段已经查过并存了缓存，这里必须优先读缓存
        // =========================================================
        String cacheKey = "_func_cache_" + functionName;
        Map<String, Object> contextVars = LogRecordContext.getVariables();

        // 1. 检查是否是 executeBefore 的函数
        // 2. 检查 Context 里有没有这个缓存 Key
        if (function.executeBefore() && contextVars != null && contextVars.containsKey(cacheKey)) {
            // 3. 命中缓存！直接返回，不再执行下面的 apply
            return (String) contextVars.get(cacheKey);
        }

        // 如果没缓存（比如不是 Before 函数，或者 Context 为空），才正常执行函数逻辑
        String value = args.length > 0 && args[0] != null ? String.valueOf(args[0]) : null;
        return function.apply(value);
    }
}