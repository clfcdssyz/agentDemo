package com.example.spring.ai.demo;

import java.util.UUID;

public class Test {

    public static void main(String[] args) {
        System.out.println(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
    }
}
