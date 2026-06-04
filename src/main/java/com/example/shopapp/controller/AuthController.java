package com.example.shopapp.controller;

import com.example.shopapp.dto.LoginRequest;
import com.example.shopapp.dto.LoginResponse;
import com.example.shopapp.dto.MemberResponse;
import com.example.shopapp.dto.SignupRequest;
import com.example.shopapp.service.AuthService;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<MemberResponse> signup(@RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @PostMapping("/session/login")
    public ResponseEntity<MemberResponse> sessionLogin(
            @RequestBody LoginRequest request,
            HttpSession session
    ) {
        return ResponseEntity.ok(authService.sessionLogin(request, session));
    }

    @PostMapping("/session/logout")
    public ResponseEntity<Map<String, String>> sessionLogout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "로그아웃되었습니다."));
    }

    @PostMapping("/jwt/login")
    public ResponseEntity<LoginResponse> jwtLogin(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.jwtLogin(request));
    }
}
