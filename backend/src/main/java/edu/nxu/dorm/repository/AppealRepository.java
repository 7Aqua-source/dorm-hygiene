package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.Appeal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppealRepository extends JpaRepository<Appeal, Long> {

    List<Appeal> findByStatusOrderByApplyTimeDesc(Byte status);

    List<Appeal> findByRecordRecordIdOrderByApplyTimeDesc(Long recordId);

    Optional<Appeal> findFirstByRecordRecordIdAndStatus(Long recordId, Byte status);
}
