package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.Rectification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RectificationRepository extends JpaRepository<Rectification, Long> {

    List<Rectification> findByStatusOrderByDeadlineAsc(Byte status);

    List<Rectification> findByRecordRecordIdOrderByDeadlineAsc(Long recordId);

    List<Rectification> findByRoomRoomIdOrderByDeadlineDesc(Long roomId);
}
