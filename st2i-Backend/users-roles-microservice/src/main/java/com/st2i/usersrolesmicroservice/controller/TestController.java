package com.st2i.usersrolesmicroservice.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/public")
    public String publicEndpoint() {
        return "Public endpoint works";
    }

    @GetMapping("/secure")
    public String secureEndpoint(Authentication auth) {
        return "Hello " + auth.getName();
    }
    @GetMapping("/admin")
    public String adminOnly() {
        return "Admin access granted";
    }
}
