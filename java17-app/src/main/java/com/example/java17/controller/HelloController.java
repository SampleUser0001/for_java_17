package com.example.java17.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller using Java 17 features
 */
@RestController
@RequestMapping("/api")
public class HelloController {

    // Java 17 Record for response
    public record HelloResponse(String message, String javaVersion, long timestamp) {}

    @GetMapping("/hello")
    public HelloResponse hello() {
        return new HelloResponse(
            "Hello from Spring Boot with Java 17!",
            System.getProperty("java.version"),
            System.currentTimeMillis()
        );
    }

    @GetMapping("/hello/{name}")
    public HelloResponse helloWithName(@PathVariable String name) {
        // Text block feature (Java 17)
        String message = """
                Hello %s!
                Welcome to Spring Boot with Java 17.
                Enjoy the new features!
                """.formatted(name);

        return new HelloResponse(
            message.trim(),
            System.getProperty("java.version"),
            System.currentTimeMillis()
        );
    }

    @GetMapping("/info")
    public String getSystemInfo() {
        var runtime = Runtime.getRuntime();

        // Java 17 features
        var version = Runtime.version();
        String versionInfo;
        if (version.feature() >= 17) {
            versionInfo = "Running on Java 17 or higher: " + version;
        } else {
            versionInfo = "Running on older Java version: " + version;
        }

        return """
                System Information:
                %s
                Available processors: %d
                Max memory: %d MB
                Free memory: %d MB
                """.formatted(
                    versionInfo,
                    runtime.availableProcessors(),
                    runtime.maxMemory() / 1024 / 1024,
                    runtime.freeMemory() / 1024 / 1024
                );
    }
}