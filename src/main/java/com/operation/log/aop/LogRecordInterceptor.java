package com.operation.log.aop;

import com.operation.log.annotation.LogRecord;
import com.operation.log.config.LogRecordProperties;
import com.operation.log.context.LogRecordContext;
import com.operation.log.evaluation.LogRecordEvaluationContext;
import com.operation.log.evaluation.LogRecordExpressionEvaluator;
import com.operation.log.model.LogRecordDTO;
import com.operation.log.service.IFunctionService;
import com.operation.log.service.ILogRecordService;
import com.operation.log.service.IOperatorGetService;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.context.expression.AnnotatedElementKey;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.util.Date;
import java.util.concurrent.Executor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class LogRecordInterceptor implements MethodInterceptor {
    @Setter
    private LogRecordOperationSource logRecordOperationSource;
    @Setter
    private String tenant;
    @Setter
    private ILogRecordService logRecordService;
    @Setter
    private IOperatorGetService operatorGetService;
    @Setter
    private IFunctionService functionService;
    @Setter
    private LogRecordProperties logRecordProperties;
    @Setter
    private Executor logRecordThreadPool;

    private final LogRecordExpressionEvaluator expressionEvaluator = new LogRecordExpressionEvaluator();

    // 正则：匹配 #functionService.execute('函数名', 参数) 的调用
    //success = "修改地址：从【#{#functionService.execute('queryOldAddress', #request.id)}】改为【#{#request.newAddr}】",
    private static final Pattern EXECUTE_PATTERN = Pattern
            .compile("execute\\s*\\(\\s*'([^']+)'\\s*,\\s*([^)]+)\\s*\\)");

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        Method method = invocation.getMethod();
        Class<?> targetClass = invocation.getThis().getClass();

        // 1. 获取注解 (Pointcut 已经校验过了，这里肯定有)
        LogRecord logRecord = logRecordOperationSource.computeLogRecordOperation(method, targetClass);

        LogRecordContext.putEmptySpan();
        Object ret = null;
        boolean success = true;
        String errorMsg = null;

        try {
            // 2. 【核心】业务执行前，预执行 executeBefore=true 的函数
            try {
                processBeforeFunctions(logRecord, method, invocation.getArguments());
            } catch (Exception e) {
                log.error("LogRecord Pre-Process Error", e);
            }

            // 3. 执行业务
            ret = invocation.proceed();
        } catch (Exception e) {
            success = false;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            try {
                // 4. 记录日志
                recordLog(method, targetClass, invocation.getArguments(), logRecord, ret, errorMsg, success);
            } catch (Exception t) {
                log.error("LogRecord Post-Process Error", t);
            } finally {
                LogRecordContext.clear();
            }
        }
        return ret;
    }

    private void processBeforeFunctions(LogRecord logRecord, Method method, Object[] args) {
        String[] templates = { logRecord.success(), logRecord.fail(), logRecord.detail() };
        LogRecordEvaluationContext context = new LogRecordEvaluationContext(
                null, method, args, new DefaultParameterNameDiscoverer(), null, null);

        for (String template : templates) {
            if (!StringUtils.hasText(template))
                continue;
            Matcher matcher = EXECUTE_PATTERN.matcher(template);
            while (matcher.find()) {
                String funcName = matcher.group(1);
                String paramSpel = matcher.group(2); // 拿到 #request.id

                // 如果是需要提前执行的函数
                if (functionService.isBeforeFunction(funcName)) {
                    /**
                     AnnotatedElementKey 讲解
                       角色：缓存池的“唯一身份证”
                       场景： SpEL 将字符串编译成 Expression 对象是非常耗时的（涉及词法分析、语法树构建）。为了性能，必须缓存。
                       问题： 假设有两个不同的类 ClassA 和 ClassB，它们都有一个方法 test()，且注解都是 @LogRecord(bizNo="#id")。
                             虽然字符串都是 "#id"，但它们的上下文环境（Context）完全不同。如果缓存 Key 只用字符串 "#id"，就会导致 B 方法误用了 A 方法的编译结果，引发类型转换错误。
                       原理： AnnotatedElementKey 封装了 (Method 对象 + Class 对象)。
                       核心作用：确保缓存 Key 的唯一性。 它保证了缓存是基于“具体某一个方法”的。
                       Cache Key = AnnotatedElementKey (哪个方法) + String (表达式内容)
                     */
                    AnnotatedElementKey key = new AnnotatedElementKey(method, method.getDeclaringClass());
                    // 解析参数值
                    Object param = expressionEvaluator.parseExpression(paramSpel, key, context);
                    // 执行函数
                    String result = functionService.execute(funcName, param);
                    // 放入缓存 (Key前缀要和 ServiceImpl 里一致)
                    LogRecordContext.putVariable("_func_cache_" + funcName, result);
                }
            }
        }
    }

    private void recordLog(Method method, Class<?> targetClass, Object[] args, LogRecord logRecordAnn, Object ret,
            String errorMsg, boolean success) {
        LogRecordEvaluationContext context = new LogRecordEvaluationContext(
                null, method, args, new DefaultParameterNameDiscoverer(), ret, errorMsg);
        context.setVariable("functionService", functionService);
        AnnotatedElementKey key = new AnnotatedElementKey(method, targetClass);

        String template = success ? logRecordAnn.success() : logRecordAnn.fail();
        if (!StringUtils.hasText(template))
            return;

        // 使用 parseTemplate 解析模版
        String action = (String) expressionEvaluator.parseTemplate(template, context);
        String bizNo = (String) expressionEvaluator.parseExpression(logRecordAnn.bizNo(), key, context);
        String operatorId = StringUtils.hasText(logRecordAnn.operator())
                ? (String) expressionEvaluator.parseExpression(logRecordAnn.operator(), key, context)
                : operatorGetService.getUser().getOperatorId();

        LogRecordDTO dto = LogRecordDTO.builder()
                .tenant(tenant).bizNo(bizNo).operator(operatorId)
                .action(action).category(logRecordAnn.category())
                .success(success).errorMsg(errorMsg).createTime(new Date()).build();

        if (logRecordProperties != null && logRecordProperties.isAsync() && logRecordThreadPool != null) {
            logRecordThreadPool.execute(() -> {
                try {
                    logRecordService.record(dto);
                } catch (Exception e) {
                    log.error("LogRecord Async Process Error", e);
                }
            });
        } else {
            logRecordService.record(dto);
        }
    }
}
