package com.operation.log;

import com.operation.log.annotation.LogRecord;
import com.operation.log.config.LogRecordProxyAutoConfiguration;
import com.operation.log.model.LogRecordDTO;
import com.operation.log.service.ILogRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.test.context.TestPropertySource;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = { LogRecordProxyAutoConfiguration.class, AsyncLogTest.TestService.class,
        AsyncLogTest.Config.class })
@TestPropertySource(properties = "operation.log.async=true")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AsyncLogTest {

    @Autowired
    private TestService testService;

    @Autowired
    private ILogRecordService logRecordService;

    @Test
    public void testAsyncLog() throws InterruptedException {
        testService.execute();
        // Wait for async log
        boolean received = ((TestLogRecordService) logRecordService).latch.await(2, TimeUnit.SECONDS);
        assertTrue(received, "Log should be recorded asynchronously");
        assertTrue(((TestLogRecordService) logRecordService).threadName.startsWith("log-record-thread-"),
                "Should run in log-record-thread, but was " + ((TestLogRecordService) logRecordService).threadName);
    }

    @Component
    public static class TestService {
        @LogRecord(success = "Success", bizNo = "1", category = "test")
        public void execute() {
        }
    }

    @TestConfiguration
    static class Config {
        @Bean
        @Primary
        public ILogRecordService testLogRecordService() {
            return new TestLogRecordService();
        }
    }

    static class TestLogRecordService implements ILogRecordService {
        CountDownLatch latch = new CountDownLatch(1);
        String threadName;

        @Override
        public void record(LogRecordDTO logRecord) {
            threadName = Thread.currentThread().getName();
            latch.countDown();
        }
    }
}
