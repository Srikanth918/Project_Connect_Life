package com.springKanth.spring_sec_demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

public class TestController {

    @GetMapping("/hello")
    public String helloPage() {
        return "hello"; // maps to hello.jsp
    }
}
