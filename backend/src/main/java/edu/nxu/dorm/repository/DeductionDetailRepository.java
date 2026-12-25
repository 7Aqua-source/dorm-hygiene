package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.DeductionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 扣分明细仓储：按记录查明细（详情页、编辑重算）与按记录批量删除（编辑时先清后插）。
 */
public interface DeductionDetailRepository extends JpaRepository<DeductionDetail, Long> {

    List<DeductionDetail> findByRecordRecordIdOrderByDetailIdAsc(Long recordId);

    @Modifying
    @Query("delete from DeductionDetail d where d.record.recordId = :recordId")
    void deleteByRecordId(@Param("recordId") Long recordId);
}
