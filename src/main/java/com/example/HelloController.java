
package com.example;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String home() {
        return "Java DevOps Application is running!";
    }

    @GetMapping("/api/hello")
    public String hello() {
        return "Hello! Spring Boot REST API is working.";
    }
}
