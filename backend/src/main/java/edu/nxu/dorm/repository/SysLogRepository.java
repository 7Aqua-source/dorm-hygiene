package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.SysLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SysLogRepository extends JpaRepository<SysLog, Long> {

    List<SysLog> findTop20ByOrderByCreateTimeDesc();

    List<SysLog> findByUserIdOrderByCreateTimeDesc(Long userId);
}
