package com.springKanth.spring_sec_demo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("hello")
    public String greet(HttpServletRequest request){
//        return "Hello World" + request.getSession().getId();
//        System.out.println("came here in the hello url");
        return "Hello security";
    }

    @GetMapping("about")
    public String about(HttpServletRequest request){
        return "SPRING-KANTH" + request.getSession().getId();
    }

    @GetMapping("test")
    public String testing(){
        return "testing out link ... ";
    }
}
