package com.secureflow.secureflow_api.auth.controller;

import com.secureflow.secureflow_api.auth.dto.RegisterRequest;
import com.secureflow.secureflow_api.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @RequestBody RegisterRequest request
    ) {

        userService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .build();
    }
}
