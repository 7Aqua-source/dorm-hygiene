package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.InspectionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 检查记录仓储。三处关键查询：
 * 1）search：房间号 + 等级 + 日期区间 + 楼栋 + 检查员 + 房间 + 学院 全部可选的条件查询，返回分页；
 * 2）rankByRoom：按楼栋与周次分组求房间平均分，用于排名统计；
 * 3）existsByTaskTaskIdAndRoomRoomId：提交前校验「一个任务一个房间只有一条记录」。
 */
public interface InspectionRecordRepository extends JpaRepository<InspectionRecord, Long> {

    @Query("select r from InspectionRecord r "
            + "where (:roomNo is null or r.room.roomNo like concat('%', :roomNo, '%')) "
            + "and (:grade is null or r.grade = :grade) "
            + "and (:startTime is null or r.checkTime >= :startTime) "
            + "and (:endTime is null or r.checkTime <= :endTime) "
            + "and (:buildingId is null or r.room.building.buildingId = :buildingId) "
            + "and (:inspectorId is null or r.inspectorId = :inspectorId) "
            + "and (:roomId is null or r.room.roomId = :roomId) "
            + "and (:college is null or exists (select 1 from Student s where s.room.roomId = r.room.roomId and s.college = :college)) "
            + "order by r.checkTime desc")
    Page<InspectionRecord> search(@Param("roomNo") String roomNo,
                                  @Param("grade") String grade,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime,
                                  @Param("buildingId") Integer buildingId,
                                  @Param("inspectorId") Long inspectorId,
                                  @Param("roomId") Long roomId,
                                  @Param("college") String college,
                                  Pageable pageable);

    @Query("select r.room.roomId, r.room.roomNo, r.room.building.buildingName, avg(r.finalScore), count(r) "
            + "from InspectionRecord r "
            + "where (:buildingId is null or r.room.building.buildingId = :buildingId) "
            + "and (:weekNo is null or r.task.weekNo = :weekNo) "
            + "group by r.room.roomId, r.room.roomNo, r.room.building.buildingName "
            + "order by avg(r.finalScore) desc")
    List<Object[]> rankByRoom(@Param("buildingId") Integer buildingId,
                              @Param("weekNo") Byte weekNo);

    boolean existsByTaskTaskIdAndRoomRoomId(Long taskId, Long roomId);

    List<InspectionRecord> findByTaskTaskId(Long taskId);

    long countByStatus(Byte status);

    Optional<InspectionRecord> findByRecordId(Long recordId);

    @Query("select coalesce(avg(r.finalScore), 0) from InspectionRecord r where r.room.roomId = :roomId")
    BigDecimal avgScoreOfRoom(@Param("roomId") Long roomId);
}
