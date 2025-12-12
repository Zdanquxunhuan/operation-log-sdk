package com.operation.log.evaluation;

import com.operation.log.context.LogRecordContext;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.ParameterNameDiscoverer;

import java.lang.reflect.Method;
import java.util.Map;

/*
角色：SpEL 表达式的“数据原料桶”

场景： 你在注解里写了 #request.id 或 #oldAddress。SpEL 引擎本身是瞎的，它不知道 request 是啥，也不知道 oldAddress 是哪来的。

原理： 它继承自 Spring 的 MethodBasedEvaluationContext。在拦截器执行时，我们会 new 一个这个类的实例，并把所有能用的数据都塞进去。
 */
public class LogRecordEvaluationContext extends MethodBasedEvaluationContext {
    public LogRecordEvaluationContext(Object rootObject, Method method, Object[] arguments,
                                      ParameterNameDiscoverer parameterNameDiscoverer,
                                      Object ret, String errorMsg) {
        super(rootObject, method, arguments, parameterNameDiscoverer);
        Map<String, Object> variables = LogRecordContext.getVariables();
        if (variables != null) {
            variables.forEach(this::setVariable);
        }
        setVariable("_ret", ret);
        setVariable("_errorMsg", errorMsg);
    }
}
