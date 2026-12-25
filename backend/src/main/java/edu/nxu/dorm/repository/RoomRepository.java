package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 房间仓储：一处派生查询（按楼栋查房间）+ 一处 @Query（楼层、房间号都可选的条件查询）。
 */
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByBuildingBuildingIdOrderByFloorNoAscRoomNoAsc(Integer buildingId);

    @Query("select r from Room r where r.building.buildingId = :buildingId "
            + "and (:floorNo is null or r.floorNo = :floorNo) "
            + "and (:roomNo is null or r.roomNo like concat('%', :roomNo, '%')) "
            + "order by r.floorNo asc, r.roomNo asc")
    List<Room> searchByBuilding(@Param("buildingId") Integer buildingId,
                                @Param("floorNo") Byte floorNo,
                                @Param("roomNo") String roomNo);
}
