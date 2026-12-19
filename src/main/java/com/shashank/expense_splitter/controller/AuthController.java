package com.shashank.expense_splitter.controller;

import com.shashank.expense_splitter.dto.LoginRequest;
import com.shashank.expense_splitter.dto.LoginResponse;
import com.shashank.expense_splitter.dto.RegisterRequest;
import com.shashank.expense_splitter.dto.UserResponse;
import com.shashank.expense_splitter.service.AuthService;
import com.shashank.expense_splitter.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }
}
