package edu.nxu.dorm.service;

import edu.nxu.dorm.common.BusinessException;
import edu.nxu.dorm.config.PasswordHasher;
import edu.nxu.dorm.config.TokenStore;
import edu.nxu.dorm.dto.LoginRequest;
import edu.nxu.dorm.entity.Student;
import edu.nxu.dorm.entity.SysUser;
import edu.nxu.dorm.repository.StudentRepository;
import edu.nxu.dorm.repository.SysUserRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录与退出（F01、F02、表 19 错误码）：
 * 1）账号不存在、密码错误统一回 401，不提示「账号不存在」以免暴露账号；
 * 2）连续 5 次密码错误锁定 15 分钟，锁定期间即使密码正确也拒绝；
 * 3）登录成功签发 token（有效期 8 小时），返回角色与所属房间，App 端存本地存储实现免登录。
 */
@Service
public class AuthService {

    private static final int MAX_FAIL = 5;
    private static final long LOCK_MILLIS = 15L * 60 * 1000;

    private final SysUserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordHasher passwordHasher;
    private final TokenStore tokenStore;
    private final LogService logService;

    /** username -> 失败次数与锁定截止时间（内存版，够课程演示） */
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public AuthService(SysUserRepository userRepository,
                       StudentRepository studentRepository,
                       PasswordHasher passwordHasher,
                       TokenStore tokenStore,
                       LogService logService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordHasher = passwordHasher;
        this.tokenStore = tokenStore;
        this.logService = logService;
    }

    public Map<String, Object> login(LoginRequest request, String ip) {
        String username = request.getUsername().trim();
        Attempt attempt = attempts.computeIfAbsent(username, k -> new Attempt());
        synchronized (attempt) {
            if (attempt.lockUntil > System.currentTimeMillis()) {
                throw new BusinessException(401, "密码错误次数过多，账号已锁定，请 15 分钟后再试");
            }
        }

        Optional<SysUser> found = userRepository.findByUsername(username);
        if (found.isEmpty() || !passwordHasher.matches(request.getPassword(), found.get().getPassword())) {
            synchronized (attempt) {
                attempt.failCount++;
                if (attempt.failCount >= MAX_FAIL) {
                    attempt.failCount = 0;
                    attempt.lockUntil = System.currentTimeMillis() + LOCK_MILLIS;
                    throw new BusinessException(401, "密码错误次数过多，账号已锁定，请 15 分钟后再试");
                }
            }
            throw new BusinessException(401, "账号或密码错误");
        }

        SysUser user = found.get();
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException(403, "账号已停用，请联系管理员");
        }
        attempts.remove(username);

        String token = tokenStore.create(user.getUserId(), user.getRole(), user.getUsername());
        logService.success(user.getUserId(), "auth", "login", String.valueOf(user.getUserId()), ip);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("tokenType", "Bearer");
        data.put("expiresIn", TokenStore.TTL_MILLIS / 1000);
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());
        data.put("roleName", roleName(user.getRole()));
        data.put("dept", user.getDept());

        // 学生额外带出房间与楼栋，登录后「我的」页直接可用（F03）
        studentRepository.findByUserId(user.getUserId()).ifPresent((Student student) -> {
            data.put("studentNo", student.getStudentNo());
            data.put("roomId", student.getRoom().getRoomId());
            data.put("roomNo", student.getRoom().getRoomNo());
            data.put("buildingName", student.getRoom().getBuilding().getBuildingName());
            data.put("isLeader", student.getIsLeader());
        });
        return data;
    }

    public void logout(String token, Long userId, String ip) {
        tokenStore.remove(token);
        logService.success(userId, "auth", "logout", null, ip);
    }

    public static String roleName(Byte role) {
        if (role == null) {
            return "未知";
        }
        return switch (role) {
            case 1 -> "学生";
            case 2 -> "检查员";
            case 3 -> "辅导员";
            case 4 -> "管理员";
            default -> "未知";
        };
    }

    /** 单账号的失败计数与锁定状态 */
    private static class Attempt {
        private int failCount;
        private long lockUntil;
    }
}
