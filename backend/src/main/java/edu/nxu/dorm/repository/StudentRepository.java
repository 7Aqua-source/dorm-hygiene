package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * 学生仓储：按登录账号查学生（确定数据范围）、按房间查成员（详情页）。
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserId(Long userId);

    List<Student> findByRoomRoomIdOrderByBedNoAsc(Long roomId);
}
