package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.config.AuthInterceptor;
import edu.nxu.dorm.dto.LoginRequest;
import edu.nxu.dorm.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 登录相关接口：API-01 登录、API-02 退出登录。
 * 登录不拦截；退出需要带 token，拦截器已校验过，这里只需把 token 从内存里删掉。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        return Result.ok(authService.login(request, http.getRemoteAddr()));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String header,
                               @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                               HttpServletRequest http) {
        String token = header == null ? null : header.substring(Math.min(7, header.length())).trim();
        authService.logout(token, userId, http.getRemoteAddr());
        return Result.ok();
    }
}
