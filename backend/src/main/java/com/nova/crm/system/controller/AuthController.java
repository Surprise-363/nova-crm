package com.nova.crm.system.controller;

import com.nova.crm.common.R;
import com.nova.crm.system.service.AuthService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody AuthService.LoginReq req) {
        return R.ok(authService.login(req));
    }

    @Data
    public static class RefreshReq {
        private String refreshToken;
    }

    @PostMapping("/refresh")
    public R<Map<String, Object>> refresh(@RequestBody RefreshReq req) {
        return R.ok(authService.refresh(req.getRefreshToken()));
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok();
    }

    @GetMapping("/me")
    public R<Map<String, Object>> me() {
        return R.ok(authService.me());
    }

    @Data
    public static class PasswordReq {
        private String oldPassword;
        private String newPassword;
    }

    @PutMapping("/password")
    public R<Void> changePassword(@RequestBody PasswordReq req) {
        authService.changePassword(req.getOldPassword(), req.getNewPassword());
        return R.ok();
    }
}