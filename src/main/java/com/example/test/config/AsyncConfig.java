package com.example.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor asyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);  // minimum number of threads
        executor.setMaxPoolSize(10);  // maximum number of threads
        executor.setQueueCapacity(500);  // queue capacity
        executor.setThreadNamePrefix("OTP-");
        executor.initialize();
        return executor;
    }
}