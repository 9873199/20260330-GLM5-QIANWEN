package com.taskplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.taskplatform.mapper")
@EnableTransactionManagement
@EnableAsync
@EnableScheduling
public class TaskPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskPlatformApplication.class, args);
    }
}