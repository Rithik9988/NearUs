
package com.nearus.nearus_api.controller;

import com.nearus.nearus_api.dto.LoginRequest;
import com.nearus.nearus_api.dto.LoginResponse;
import com.nearus.nearus_api.dto.RegisterRequest;
import com.nearus.nearus_api.dto.RegisterResponse;
import com.nearus.nearus_api.service.LoginService;
import com.nearus.nearus_api.service.RegistrationService;

import jakarta.validation.Valid;
import com.nearus.nearus_api.dto.LoginRequest;
import com.nearus.nearus_api.dto.LoginResponse;
import org.springframework.web.bind.annotation.RequestBody;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final LoginService loginService;

    public RegistrationController(
            RegistrationService registrationService,LoginService loginService) {
        this.registrationService = registrationService;
        this.loginService=loginService;
    }


@PostMapping("/register")
public ResponseEntity<RegisterResponse> register(
        @Valid @RequestBody RegisterRequest request) {

    RegisterResponse response =
            registrationService.register(request);

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
}
@PostMapping("/login")
public ResponseEntity<LoginResponse> login(
        @Valid @RequestBody LoginRequest request) {
    LoginResponse response = loginService.login(request);
    return ResponseEntity.ok(response);
}
}
