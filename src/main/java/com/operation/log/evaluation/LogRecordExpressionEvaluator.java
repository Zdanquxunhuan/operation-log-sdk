package com.operation.log.evaluation;

import org.springframework.context.expression.AnnotatedElementKey;
import org.springframework.context.expression.CachedExpressionEvaluator;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ParserContext;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/*
A. getExpression(...).getValue(...)
对应代码：expressionEvaluator.parseExpression(bizNo, ...)
模式：标准模式 (Standard Mode)
作用：解析“纯代码”。
它认为字符串里的每一个字符都是代码。
例子：#request.id
解析逻辑：直接去 Context 找 request 对象，取 id 属性。
为何用它：用于解析 bizNo、condition 等不需要拼接中文的字段。同时，它利用 this.expressionCache 进行了缓存，避免重复编译，性能极高。

B. parseExpression(..., TEMPLATE_EXPRESSION).getValue(...)
对应代码：expressionEvaluator.parseTemplate(success, ...)
模式：模版模式 (Template Mode)
作用：解析“混合文本”。
它认为字符串是普通文本，只有被 #{ } 包裹的部分才是代码。
例子："修改了订单：#{#orderId}"
解析逻辑：保留 "修改了订单："，然后计算 orderId，最后拼接。
为何用它：用于解析 success、fail 等人类可读的日志描述。如果不开启这个模式，SpEL 会把中文当成代码解析从而报错。
 */
@Component
public class LogRecordExpressionEvaluator extends CachedExpressionEvaluator {

    // 缓存 Map
    private final Map<ExpressionKey, Expression> expressionCache = new ConcurrentHashMap<>(64);

    // 1. 解析普通表达式 (Condition, BizNo)
    public Object parseExpression(String expression, AnnotatedElementKey elementKey, EvaluationContext evalContext) {
        return getExpression(this.expressionCache, elementKey, expression).getValue(evalContext);
    }

    // 2. 解析模板 (Success, Fail) - 重点修复这里
    public Object parseTemplate(String template, EvaluationContext evalContext) {
        return getParser().parseExpression(template, ParserContext.TEMPLATE_EXPRESSION).getValue(evalContext);
    }
}
