package edu.nxu.dorm.config;

import edu.nxu.dorm.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * 鉴权拦截器：校验 Authorization: Bearer <token>。
 * 通过后把用户 id 与角色放进 request 属性（currentUserId / currentUserRole），控制层按角色做数据范围校验。
 * 全班统一约定：鉴权失败仍返回 HTTP 200，用业务码 401 表达，App 端据此区分「登录过期」与「网络错误」。
 * 注意 Boot 4 用的是 Jackson 3，包名是 tools.jackson.databind。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String CURRENT_USER_ID = "currentUserId";
    public static final String CURRENT_USER_ROLE = "currentUserRole";

    private final TokenStore tokenStore;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(TokenStore tokenStore, ObjectMapper objectMapper) {
        this.tokenStore = tokenStore;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            TokenStore.Session session = tokenStore.get(header.substring(7).trim());
            if (session != null) {
                request.setAttribute(CURRENT_USER_ID, session.getUserId());
                request.setAttribute(CURRENT_USER_ROLE, session.getRole());
                return true;
            }
        }
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(401, "未登录或登录已过期")));
        return false;
    }
}
