package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.PageResult;
import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.config.AuthInterceptor;
import edu.nxu.dorm.entity.InspectionTask;
import edu.nxu.dorm.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 检查任务接口：API-03 我的任务（分页）、API-04 任务下房间列表（楼层、房间号条件查询）。
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/my")
    public Result<PageResult<InspectionTask>> myTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role) {
        return Result.ok(taskService.myTasks(userId, role, page, size));
    }

    @GetMapping("/{id}/rooms")
    public Result<Map<String, Object>> rooms(
            @PathVariable("id") Long taskId,
            @RequestParam(required = false) Byte floor,
            @RequestParam(required = false) String roomNo,
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
            @RequestAttribute(AuthInterceptor.CURRENT_USER_ROLE) Byte role) {
        return Result.ok(taskService.roomsOfTask(taskId, floor, roomNo, userId, role));
    }
}
