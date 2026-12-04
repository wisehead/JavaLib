package com.example.demo.controller;

import com.example.demo.model.HelloRequest;
import com.example.demo.model.HelloResponse;
import com.example.demo.service.HelloService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloController {

    private final HelloService helloService;

    public HelloController(HelloService helloService) {
        this.helloService = helloService;
    }

    @GetMapping("/hello")
    public HelloResponse hello(
            @RequestParam(defaultValue = "World") @NotBlank @Size(max = 50) String name) {
        return helloService.sayHello(name);
    }

    @PostMapping("/hello")
    public HelloResponse hello(@Valid @RequestBody HelloRequest request) {
        return helloService.sayHello(request.name());
    }
}
