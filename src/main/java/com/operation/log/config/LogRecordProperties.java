package com.operation.log.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "operation.log")
public class LogRecordProperties {

    /**
     * Whether to enable asynchronous logging. Default is false.
     */
    private boolean async = false;

    /**
     * Thread pool configuration for asynchronous logging.
     */
    private ThreadPool threadPool = new ThreadPool();

    @Data
    public static class ThreadPool {
        private int corePoolSize = 10;
        private int maxPoolSize = 50;
        private int queueCapacity = 1000;
        private int keepAliveSeconds = 60;
        private String threadNamePrefix = "log-record-thread-";
    }
}
