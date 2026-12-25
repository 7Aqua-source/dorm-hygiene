package edu.nxu.dorm.service;

import edu.nxu.dorm.entity.SysLog;
import edu.nxu.dorm.repository.SysLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 操作日志：写操作成功后落一条 sys_log，失败只记应用日志，不影响主流程。
 */
@Service
public class LogService {

    private static final Logger log = LoggerFactory.getLogger(LogService.class);

    private final SysLogRepository sysLogRepository;

    public LogService(SysLogRepository sysLogRepository) {
        this.sysLogRepository = sysLogRepository;
    }

    public void success(Long userId, String module, String action, String targetId, String ip) {
        try {
            SysLog entity = new SysLog();
            entity.setUserId(userId == null ? 0L : userId);
            entity.setModule(module);
            entity.setAction(action);
            entity.setTargetId(targetId);
            entity.setIp(ip);
            entity.setResult((byte) 1);
            entity.setCreateTime(LocalDateTime.now());
            sysLogRepository.save(entity);
        } catch (RuntimeException e) {
            log.warn("写操作日志失败：{}", e.getMessage());
        }
    }
}
