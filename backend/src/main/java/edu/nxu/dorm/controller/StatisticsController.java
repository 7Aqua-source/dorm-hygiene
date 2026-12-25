package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.repository.InspectionRecordRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 排名统计：API-11。按楼栋与周次统计房间平均分并降序排名（F18）。
 * 排序在 SQL 里做（order by avg(final_score) desc），这里只补名次与四舍五入。
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final InspectionRecordRepository recordRepository;

    public StatisticsController(InspectionRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    @GetMapping("/rank")
    public Result<Map<String, Object>> rank(@RequestParam(required = false) Integer buildingId,
                                            @RequestParam(required = false) Byte weekNo) {
        List<Object[]> rows = recordRepository.rankByRoom(buildingId, weekNo);
        List<Map<String, Object>> list = new ArrayList<>();
        int index = 1;
        for (Object[] row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("rank", index++);
            item.put("roomId", row[0]);
            item.put("roomNo", row[1]);
            item.put("buildingName", row[2]);
            BigDecimal avg = row[3] == null ? BigDecimal.ZERO
                    : new BigDecimal(row[3].toString()).setScale(2, RoundingMode.HALF_UP);
            item.put("avgScore", avg);
            item.put("recordCount", row[4]);
            list.add(item);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("buildingId", buildingId);
        data.put("weekNo", weekNo);
        data.put("total", list.size());
        data.put("list", list);
        return Result.ok(data);
    }
}
