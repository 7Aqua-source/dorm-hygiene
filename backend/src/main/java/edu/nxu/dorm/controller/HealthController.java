package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 连通性自检接口。故意放在 /api 之外，加鉴权拦截器后也不用额外放行。
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }
}
