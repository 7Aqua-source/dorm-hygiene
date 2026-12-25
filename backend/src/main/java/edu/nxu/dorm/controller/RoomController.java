package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.BusinessException;
import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.entity.Student;
import edu.nxu.dorm.repository.RoomRepository;
import edu.nxu.dorm.repository.StudentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 房间成员：API-19，按房间查住宿学生（F21），记录详情页展示成员用。
 */
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomRepository roomRepository;
    private final StudentRepository studentRepository;

    public RoomController(RoomRepository roomRepository, StudentRepository studentRepository) {
        this.roomRepository = roomRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/{id}/students")
    public Result<Map<String, Object>> students(@PathVariable("id") Long roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new BusinessException(404, "房间不存在");
        }
        List<Student> students = studentRepository.findByRoomRoomIdOrderByBedNoAsc(roomId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("roomId", roomId);
        data.put("total", students.size());
        data.put("list", students);
        return Result.ok(data);
    }
}
