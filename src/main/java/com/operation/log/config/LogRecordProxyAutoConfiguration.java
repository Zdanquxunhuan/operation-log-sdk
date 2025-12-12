package com.operation.log.config;

import com.operation.log.aop.LogRecordInterceptor;
import com.operation.log.aop.LogRecordOperationSource;
import com.operation.log.aop.LogRecordPointcut;
import com.operation.log.model.Operator;
import com.operation.log.service.IFunctionService;
import com.operation.log.service.ILogRecordService;
import com.operation.log.service.IOperatorGetService;
import com.operation.log.service.IParseFunction;
import com.operation.log.service.impl.DefaultFunctionServiceImpl;
import com.operation.log.service.impl.ParseFunctionFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Configuration
@EnableConfigurationProperties(LogRecordProperties.class)
public class LogRecordProxyAutoConfiguration {

    @Bean
    public LogRecordOperationSource logRecordOperationSource() {
        return new LogRecordOperationSource();
    }

    @Bean
    public ParseFunctionFactory parseFunctionFactory(@Autowired(required = false) List<IParseFunction> parseFunctions) {
        return new ParseFunctionFactory(parseFunctions);
    }

    @Bean
    @ConditionalOnMissingBean(IFunctionService.class)
    public IFunctionService functionService(ParseFunctionFactory factory) {
        return new DefaultFunctionServiceImpl(factory);
    }

    @Bean
    @ConditionalOnMissingBean(IOperatorGetService.class)
    public IOperatorGetService operatorGetService() {
        return () -> new Operator("system"); // 默认实现
    }

    @Bean
    @ConditionalOnMissingBean(ILogRecordService.class)
    public ILogRecordService logRecordService() {
        return dto -> log.info("【日志落库】{}", dto); // 默认实现
    }

    @Bean
    @ConditionalOnMissingBean(name = "logRecordThreadPool")
    @ConditionalOnProperty(prefix = "operation.log", name = "async", havingValue = "true")
    public Executor logRecordThreadPool(LogRecordProperties properties) {
        LogRecordProperties.ThreadPool pool = properties.getThreadPool();
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(pool.getCorePoolSize());
        executor.setMaxPoolSize(pool.getMaxPoolSize());
        executor.setQueueCapacity(pool.getQueueCapacity());
        executor.setKeepAliveSeconds(pool.getKeepAliveSeconds());
        executor.setThreadNamePrefix(pool.getThreadNamePrefix());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Bean
    public LogRecordInterceptor logRecordInterceptor(LogRecordOperationSource source,
            ILogRecordService logRecordService,
            IOperatorGetService operatorGetService,
            IFunctionService functionService,
            LogRecordProperties properties,
            @Autowired(required = false) Executor logRecordThreadPool) {
        LogRecordInterceptor interceptor = new LogRecordInterceptor();
        interceptor.setLogRecordOperationSource(source);
        interceptor.setLogRecordService(logRecordService);
        interceptor.setOperatorGetService(operatorGetService);
        interceptor.setFunctionService(functionService);
        interceptor.setTenant("default");
        interceptor.setLogRecordProperties(properties);
        interceptor.setLogRecordThreadPool(logRecordThreadPool);
        return interceptor;
    }

    @Bean
    public DefaultPointcutAdvisor logRecordAdvisor(LogRecordInterceptor interceptor, LogRecordOperationSource source) {
        LogRecordPointcut pointcut = new LogRecordPointcut();
        pointcut.setLogRecordOperationSource(source);
        return new DefaultPointcutAdvisor(pointcut, interceptor);
    }
}
