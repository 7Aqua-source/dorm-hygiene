package edu.nxu.dorm.config;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录态存储：内存 Map，token -> 会话（用户标识、角色、过期时间）。
 * 按设计文档约定 token 有效期 8 小时，过期即视为 401；后端重启后全体重新登录，这是内存方案的代价。
 */
@Component
public class TokenStore {

    /** token 有效期：8 小时（毫秒） */
    public static final long TTL_MILLIS = 8L * 60 * 60 * 1000;

    private final Map<String, Session> tokens = new ConcurrentHashMap<>();

    public String create(Long userId, Byte role, String username) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokens.put(token, new Session(userId, role, username, System.currentTimeMillis() + TTL_MILLIS));
        return token;
    }

    /** 取会话；不存在或已过期都返回 null */
    public Session get(String token) {
        if (token == null) {
            return null;
        }
        Session session = tokens.get(token);
        if (session == null) {
            return null;
        }
        if (session.expireAt < System.currentTimeMillis()) {
            tokens.remove(token);
            return null;
        }
        return session;
    }

    public void remove(String token) {
        if (token != null) {
            tokens.remove(token);
        }
    }

    /** 一次会话：谁登录的、什么角色、什么时候失效 */
    public static class Session {

        private final Long userId;
        private final Byte role;
        private final String username;
        private final long expireAt;

        public Session(Long userId, Byte role, String username, long expireAt) {
            this.userId = userId;
            this.role = role;
            this.username = username;
            this.expireAt = expireAt;
        }

        public Long getUserId() {
            return userId;
        }

        public Byte getRole() {
            return role;
        }

        public String getUsername() {
            return username;
        }

        public long getExpireAt() {
            return expireAt;
        }
    }
}
