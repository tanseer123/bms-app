package com.bms.bmsapi.controller;

import com.bms.bmsapi.dto.LoginRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
@RequestMapping("/auth")
public class AuthController {

    // For local testing, use a dummy check.
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        // For example, allow username "user" and password "pass"
        if ("vikaspioneers@gmail.com".equals(loginRequest.getUsername()) && "Vikas@123".equals(loginRequest.getPassword())) {
            // Return a dummy token; in a real app, this might be a JWT
            String dummyToken = "DUMMY_TOKEN_FOR_LOCAL_TESTING";
            return ResponseEntity.ok(Collections.singletonMap("token", dummyToken));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap("error", "Invalid credentials"));
        }
    }
}
