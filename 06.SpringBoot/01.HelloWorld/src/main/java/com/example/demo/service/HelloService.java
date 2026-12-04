package com.example.demo.service;

import com.example.demo.model.HelloResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class HelloService {

    private final String greeting;

    public HelloService(@Value("${demo.greeting}") String greeting) {
        this.greeting = greeting;
    }

    public HelloResponse sayHello(String name) {
        return new HelloResponse(greeting + ", " + name.strip() + "!");
    }
}
