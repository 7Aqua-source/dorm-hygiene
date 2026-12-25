package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.config.AuthInterceptor;
import edu.nxu.dorm.dto.RectificationRequest;
import edu.nxu.dorm.dto.RectificationSubmitRequest;
import edu.nxu.dorm.dto.RectificationVerifyRequest;
import edu.nxu.dorm.entity.Rectification;
import edu.nxu.dorm.service.RectificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 整改接口：API-15 下达、API-16 提交整改材料、API-17 复检。
 */
@RestController
@RequestMapping("/api/rectifications")
public class RectificationController {

    private final RectificationService rectificationService;

    public RectificationController(RectificationService rectificationService) {
        this.rectificationService = rectificationService;
    }

    @PostMapping
    public Result<Rectification> create(@Valid @RequestBody RectificationRequest request,
                                        @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                                        @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role,
                                        HttpServletRequest http) {
        return Result.ok(rectificationService.create(request, userId, role, http.getRemoteAddr()));
    }

    @PostMapping("/{id}/submit")
    public Result<Rectification> submit(@PathVariable("id") Long id,
                                        @Valid @RequestBody RectificationSubmitRequest request,
                                        @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                                        @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role,
                                        HttpServletRequest http) {
        return Result.ok(rectificationService.submit(id, request, userId, role, http.getRemoteAddr()));
    }

    @PutMapping("/{id}/verify")
    public Result<Rectification> verify(@PathVariable("id") Long id,
                                        @Valid @RequestBody RectificationVerifyRequest request,
                                        @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                                        @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role,
                                        HttpServletRequest http) {
        return Result.ok(rectificationService.verify(id, request, userId, role, http.getRemoteAddr()));
    }

    @GetMapping
    public Result<List<Rectification>> list(@RequestParam(required = false) Byte status) {
        return Result.ok(rectificationService.list(status));
    }
}
