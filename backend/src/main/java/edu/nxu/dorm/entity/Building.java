package edu.nxu.dorm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 宿舍楼。对应表 8 building，与房间是 1:N（房间侧持有 @ManyToOne）。
 */
@Entity
@Table(name = "building")
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "building_id")
    private Integer buildingId;

    @Column(name = "building_name", nullable = false, length = 30)
    private String buildingName;

    @Column(name = "campus", nullable = false, length = 30)
    private String campus;

    @Column(name = "floor_count", nullable = false)
    private Byte floorCount;

    @Column(name = "gender", nullable = false)
    private Byte gender;

    @Column(name = "manager_id")
    private Long managerId;

    @Column(name = "remark", length = 200)
    private String remark;

    public Integer getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(Integer buildingId) {
        this.buildingId = buildingId;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public String getCampus() {
        return campus;
    }

    public void setCampus(String campus) {
        this.campus = campus;
    }

    public Byte getFloorCount() {
        return floorCount;
    }

    public void setFloorCount(Byte floorCount) {
        this.floorCount = floorCount;
    }

    public Byte getGender() {
        return gender;
    }

    public void setGender(Byte gender) {
        this.gender = gender;
    }

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
