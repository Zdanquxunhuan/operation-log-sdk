package com.operation.log.aop;

import com.operation.log.annotation.LogRecord;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;

/*
  作用：去方法上找 @LogRecord 注解。
 */
public class LogRecordOperationSource {
    public LogRecord computeLogRecordOperation(Method method, Class<?> targetClass) {
        // 1. 读注解
        LogRecord annotation = AnnotatedElementUtils.findMergedAnnotation(method, LogRecord.class);

        // 2. 如果没注解，直接返回 null
        if (annotation == null) {
            return null;
        }

        // 3. 【Fail-Fast 核心】立即校验必填项！
        // 既然业务必须要 bizNo，那如果为空，就在这里直接炸掉
        if (!StringUtils.hasText(annotation.bizNo())) {
            throw new IllegalStateException(
                    String.format("LogRecord注解配置错误！方法 [%s] 必须配置 bizNo 属性", method.getName())
            );
        }

        if (!StringUtils.hasText(annotation.success())) {
            throw new IllegalStateException(
                    String.format("LogRecord注解配置错误！方法 [%s] success 为空", method.getName())
            );
        }

        if (!StringUtils.hasText(annotation.fail())) {
            throw new IllegalStateException(
                    String.format("LogRecord注解配置错误！方法 [%s] fail 为空", method.getName())
            );
        }

        return annotation;
    }
}
