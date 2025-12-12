package com.operation.log.aop;

import org.springframework.aop.support.StaticMethodMatcherPointcut;

import java.io.Serializable;
import java.lang.reflect.Method;

public class LogRecordPointcut extends StaticMethodMatcherPointcut implements Serializable {
    private LogRecordOperationSource logRecordOperationSource;
    public void setLogRecordOperationSource(LogRecordOperationSource source) { this.logRecordOperationSource = source; }

    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        return logRecordOperationSource.computeLogRecordOperation(method, targetClass) != null;
    }
}
