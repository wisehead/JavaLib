package com.example.demo.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HelloRequest(
        @NotBlank(message = "name 不能为空或只包含空格")
        @Size(max = 50, message = "name 长度不能超过 50")
        String name) {
}
