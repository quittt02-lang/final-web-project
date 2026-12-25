package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {
    // Проверяем файл до запуска Spring, пока база ещё не открыта.
    public static final boolean firstRun = !new java.io.File("data/polls.properties").exists();

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
