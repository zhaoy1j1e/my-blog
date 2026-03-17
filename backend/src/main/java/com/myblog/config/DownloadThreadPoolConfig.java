package com.myblog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class DownloadThreadPoolConfig {

    // 读取配置
    @Value("${blog.thread.pool.core-size}")
    private int coreSize;
    @Value("${blog.thread.pool.max-size}")
    private int maxSize;
    @Value("${blog.thread.pool.queue-capacity}")
    private int queueCapacity;
    @Value("${blog.thread.pool.keep-alive-seconds}")
    private int keepAliveSeconds;

    // 定义文件下载专用线程池
    @Bean("downloadExecutor")
    public Executor downloadExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(coreSize);
        executor.setMaxPoolSize(maxSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        // 线程前缀名
        executor.setThreadNamePrefix("file-download-");
        // 拒绝策略
        executor.setRejectedExecutionHandler(new RejectedExecutionHandler() {
            @Override
            public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                throw new RuntimeException("当前资源访问人数过多，请稍后重试");
            }
        });
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();
        return executor;
    }

}
