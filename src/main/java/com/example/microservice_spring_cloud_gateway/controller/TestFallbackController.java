package com.example.microservice_spring_cloud_gateway.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestFallbackController {

    @GetMapping("/test-fallback")
    public String circuitbreakerfallback() {
        return "This is a fallback";
    }

}
