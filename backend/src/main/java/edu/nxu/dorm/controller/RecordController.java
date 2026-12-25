package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.PageResult;
import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.config.AuthInterceptor;
import edu.nxu.dorm.dto.RecordRequest;
import edu.nxu.dorm.service.RecordService;
import edu.nxu.dorm.vo.RecordVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

/**
 * 检查记录接口：API-05 列表（条件 + 分页）、API-06 详情、API-07 新增、API-08 编辑、API-09 删除。
 * 数据范围与角色校验都在 Service 里做，Controller 只负责取参数与拼统一响应体。
 */
@RestController
@RequestMapping("/api/records")
public class RecordController {

    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping
    public Result<PageResult<RecordVO>> page(
            @RequestParam(required = false) String roomNo,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer buildingId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role) {
        return Result.ok(recordService.page(roomNo, grade, startDate, endDate, buildingId, page, size, userId, role));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable("id") Long id,
                                              @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                                              @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role) {
        return Result.ok(recordService.detail(id, userId, role));
    }

    @PostMapping
    public Result<RecordVO> create(@Valid @RequestBody RecordRequest request,
                                   @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                                   @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role,
                                   HttpServletRequest http) {
        return Result.ok(recordService.create(request, userId, role, http.getRemoteAddr()));
    }

    @PutMapping("/{id}")
    public Result<RecordVO> update(@PathVariable("id") Long id,
                                   @Valid @RequestBody RecordRequest request,
                                   @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                                   @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role,
                                   HttpServletRequest http) {
        return Result.ok(recordService.update(id, request, userId, role, http.getRemoteAddr()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id,
                               @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                               @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role,
                               HttpServletRequest http) {
        recordService.delete(id, userId, role, http.getRemoteAddr());
        return Result.ok();
    }
}
