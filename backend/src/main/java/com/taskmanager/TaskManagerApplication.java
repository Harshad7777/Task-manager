package com.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
public class TaskManagerApplication {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(TaskManagerApplication.class, args);
    }
}
