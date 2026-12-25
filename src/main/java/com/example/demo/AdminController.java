package com.example.demo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AdminController {
    @Value("${POLL_PASSWORD:admin}")
    private String password;

    @GetMapping("/admin")
    public boolean isAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute("admin"));
    }

    @PostMapping(value = "/login", consumes = "application/json")
    public void login(@RequestBody Login form, HttpServletRequest request) {
        if (!"admin".equals(form.name) || !password.equals(form.password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("admin", true);
    }

    @PostMapping(value = "/logout", consumes = "application/json")
    public void logout(HttpSession session) {
        session.invalidate();
    }

    public record Login(String name, String password) {}
}
