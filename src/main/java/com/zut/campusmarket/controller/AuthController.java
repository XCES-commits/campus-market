package com.zut.campusmarket.controller;

import com.zut.campusmarket.common.Result;
import com.zut.campusmarket.dto.LoginRequest;
import com.zut.campusmarket.dto.LoginResponse;
import com.zut.campusmarket.dto.RegisterRequest;
import com.zut.campusmarket.entity.User;
import com.zut.campusmarket.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest req) {
        return Result.ok(userService.register(req));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(userService.login(req));
    }
}
