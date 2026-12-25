package edu.nxu.dorm.service;

import edu.nxu.dorm.common.BusinessException;
import edu.nxu.dorm.common.PageResult;
import edu.nxu.dorm.entity.InspectionRecord;
import edu.nxu.dorm.entity.InspectionTask;
import edu.nxu.dorm.entity.Room;
import edu.nxu.dorm.repository.InspectionRecordRepository;
import edu.nxu.dorm.repository.InspectionTaskRepository;
import edu.nxu.dorm.repository.RoomRepository;
import edu.nxu.dorm.vo.RecordVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 检查任务与任务下房间（API-03、API-04，功能 F04、F05、F19）：
 * 检查员只能看自己的任务；管理员可以看全部。任务下的房间按楼层、房间号条件过滤，并顺带返回是否已打过分。
 */
@Service
public class TaskService {

    private final InspectionTaskRepository taskRepository;
    private final RoomRepository roomRepository;
    private final InspectionRecordRepository recordRepository;

    public TaskService(InspectionTaskRepository taskRepository,
                       RoomRepository roomRepository,
                       InspectionRecordRepository recordRepository) {
        this.taskRepository = taskRepository;
        this.roomRepository = roomRepository;
        this.recordRepository = recordRepository;
    }

    public PageResult<InspectionTask> myTasks(Long userId, Byte role, int page, int size) {
        if (role == null || (role != 2 && role != 4)) {
            throw new BusinessException(403, "只有检查员或管理员可以查看检查任务");
        }
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        Page<InspectionTask> result = role == 4
                ? taskRepository.findAllByOrderByPlanDateDesc(pageable)
                : taskRepository.findByInspectorIdOrderByPlanDateDesc(userId, pageable);
        return new PageResult<>(result.getContent(), result.getTotalElements(), result.getNumber(), result.getSize());
    }

    /** 任务下房间列表：附带每间房是否已有记录，App 打分页据此决定是新增还是编辑 */
    public Map<String, Object> roomsOfTask(Long taskId, Byte floorNo, String roomNo, Long userId, Byte role) {
        InspectionTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(404, "任务不存在"));
        if (role == null || (role != 2 && role != 4)) {
            throw new BusinessException(403, "只有检查员或管理员可以查看任务房间");
        }
        if (role == 2 && !task.getInspectorId().equals(userId)) {
            throw new BusinessException(403, "该任务不属于当前检查员");
        }

        List<Room> rooms = roomRepository.searchByBuilding(task.getBuilding().getBuildingId(), floorNo,
                (roomNo == null || roomNo.isBlank()) ? null : roomNo.trim());
        Map<Long, Long> recordIds = new LinkedHashMap<>();
        for (InspectionRecord record : recordRepository.findByTaskTaskId(taskId)) {
            recordIds.put(record.getRoom().getRoomId(), record.getRecordId());
        }

        List<Map<String, Object>> list = new ArrayList<>();
        for (Room room : rooms) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("roomId", room.getRoomId());
            row.put("roomNo", room.getRoomNo());
            row.put("floorNo", room.getFloorNo());
            row.put("capacity", room.getCapacity());
            row.put("roomStatus", room.getRoomStatus());
            row.put("lastScore", room.getLastScore());
            row.put("recordId", recordIds.get(room.getRoomId()));
            list.add(row);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("taskId", task.getTaskId());
        data.put("taskName", task.getTaskName());
        data.put("buildingId", task.getBuilding().getBuildingId());
        data.put("buildingName", task.getBuilding().getBuildingName());
        data.put("total", list.size());
        data.put("list", list);
        return data;
    }

    public List<InspectionTask> tasksOfBuilding(Integer buildingId) {
        return taskRepository.findByBuildingBuildingId(buildingId);
    }

    public List<RecordVO> recordsOfTask(Long taskId) {
        List<RecordVO> list = new ArrayList<>();
        for (InspectionRecord record : recordRepository.findByTaskTaskId(taskId)) {
            list.add(RecordVO.of(record));
        }
        return list;
    }
}
