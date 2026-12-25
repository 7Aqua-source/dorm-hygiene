package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BuildingRepository extends JpaRepository<Building, Integer> {

    List<Building> findAllByOrderByBuildingIdAsc();
}
