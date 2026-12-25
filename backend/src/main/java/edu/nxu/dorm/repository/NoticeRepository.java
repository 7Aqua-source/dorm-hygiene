package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findByStatusOrderByPublishTimeDesc(Byte status);
}
