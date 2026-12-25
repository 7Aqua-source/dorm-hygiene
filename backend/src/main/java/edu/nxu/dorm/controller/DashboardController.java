package edu.nxu.dorm.controller;

import edu.nxu.dorm.entity.Building;
import edu.nxu.dorm.entity.InspectionRecord;
import edu.nxu.dorm.repository.BuildingRepository;
import edu.nxu.dorm.repository.InspectionRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thymeleaf 数据看板（F22）：记录列表 + 条件查询（楼栋、等级、日期），不分页，全部读库。
 * 与 App 走同一套 Repository，不复制 SQL，保证看板数字和接口一致。
 */
@Controller
public class DashboardController {

    private final InspectionRecordRepository recordRepository;
    private final BuildingRepository buildingRepository;

    public DashboardController(InspectionRecordRepository recordRepository, BuildingRepository buildingRepository) {
        this.recordRepository = recordRepository;
        this.buildingRepository = buildingRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) Integer buildingId,
                            @RequestParam(required = false) String grade,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                            Model model) {
        String gradeParam = (grade == null || grade.isBlank()) ? null : grade.trim().toUpperCase();
        List<InspectionRecord> records = recordRepository.search(
                null, gradeParam,
                startDate == null ? null : startDate.atStartOfDay(),
                endDate == null ? null : endDate.atTime(LocalTime.of(23, 59, 59)),
                buildingId, null, null, null,
                PageRequest.of(0, 200)).getContent();

        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal sum = BigDecimal.ZERO;
        Map<String, Integer> gradeCount = new LinkedHashMap<>();
        gradeCount.put("A", 0);
        gradeCount.put("B", 0);
        gradeCount.put("C", 0);
        gradeCount.put("D", 0);
        for (InspectionRecord record : records) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("recordId", record.getRecordId());
            row.put("buildingName", record.getRoom().getBuilding().getBuildingName());
            row.put("roomNo", record.getRoom().getRoomNo());
            row.put("taskName", record.getTask().getTaskName());
            row.put("checkTime", record.getCheckTime());
            row.put("finalScore", record.getFinalScore());
            row.put("grade", record.getGrade());
            row.put("status", record.getStatus());
            rows.add(row);
            sum = sum.add(record.getFinalScore());
            gradeCount.merge(record.getGrade(), 1, Integer::sum);
        }

        List<Building> buildings = buildingRepository.findAllByOrderByBuildingIdAsc();
        model.addAttribute("rows", rows);
        model.addAttribute("buildings", buildings);
        model.addAttribute("gradeCount", gradeCount);
        model.addAttribute("total", rows.size());
        model.addAttribute("avgScore", rows.isEmpty() ? "0.00"
                : sum.divide(BigDecimal.valueOf(rows.size()), 2, RoundingMode.HALF_UP).toPlainString());
        model.addAttribute("qBuildingId", buildingId);
        model.addAttribute("qGrade", gradeParam);
        model.addAttribute("qStartDate", startDate);
        model.addAttribute("qEndDate", endDate);
        return "dashboard";
    }
}
