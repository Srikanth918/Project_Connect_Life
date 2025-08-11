package com.springKanth.spring_sec_demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/jsp-login")
    public String loginPage() {
        return "jsp-login"; // JSP file name without .jsp
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register"; // JSP for registration
    }
}
