package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.InspectionTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 检查任务仓储：findByInspectorId 是派生查询 + 分页（我的任务），findByBuilding 供任务下房间与统计使用。
 */
public interface InspectionTaskRepository extends JpaRepository<InspectionTask, Long> {

    Page<InspectionTask> findByInspectorIdOrderByPlanDateDesc(Long inspectorId, Pageable pageable);

    Page<InspectionTask> findAllByOrderByPlanDateDesc(Pageable pageable);

    List<InspectionTask> findByBuildingBuildingId(Integer buildingId);
}
