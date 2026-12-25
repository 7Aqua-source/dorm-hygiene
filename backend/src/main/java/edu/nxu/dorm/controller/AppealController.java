package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.config.AuthInterceptor;
import edu.nxu.dorm.dto.AppealRequest;
import edu.nxu.dorm.dto.AppealReviewRequest;
import edu.nxu.dorm.entity.Appeal;
import edu.nxu.dorm.service.AppealService;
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
 * 申诉接口：API-13 提交申诉（学生）、API-14 复核申诉（辅导员/管理员）。
 * GET 列表仅用于演示与看板排查，可按状态过滤。
 */
@RestController
@RequestMapping("/api/appeals")
public class AppealController {

    private final AppealService appealService;

    public AppealController(AppealService appealService) {
        this.appealService = appealService;
    }

    @PostMapping
    public Result<Appeal> submit(@Valid @RequestBody AppealRequest request,
                                 @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                                 @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role,
                                 HttpServletRequest http) {
        return Result.ok(appealService.submit(request, userId, role, http.getRemoteAddr()));
    }

    @PutMapping("/{id}/review")
    public Result<Appeal> review(@PathVariable("id") Long id,
                                 @Valid @RequestBody AppealReviewRequest request,
                                 @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                                 @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role,
                                 HttpServletRequest http) {
        return Result.ok(appealService.review(id, request, userId, role, http.getRemoteAddr()));
    }

    @GetMapping
    public Result<List<Appeal>> list(@RequestParam(required = false) Byte status) {
        return Result.ok(appealService.list(status));
    }
}
