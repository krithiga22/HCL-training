package com.example.practice.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class LifecycleBean implements CommandLineRunner {

    @PostConstruct
    public void init() {
        System.out.println("Bean initialized – @PostConstruct");
    }

    @Override
    public void run(String... args) {
        System.out.println("Application is running");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("Bean destroyed – @PreDestroy");
    }
}
