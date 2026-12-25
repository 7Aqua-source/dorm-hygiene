package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.entity.Building;
import edu.nxu.dorm.repository.BuildingRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 楼栋列表：API-18，供 App 下拉选择与看板筛选使用（F19）。
 */
@RestController
@RequestMapping("/api/buildings")
public class BuildingController {

    private final BuildingRepository buildingRepository;

    public BuildingController(BuildingRepository buildingRepository) {
        this.buildingRepository = buildingRepository;
    }

    @GetMapping
    public Result<List<Building>> list() {
        return Result.ok(buildingRepository.findAllByOrderByBuildingIdAsc());
    }
}
