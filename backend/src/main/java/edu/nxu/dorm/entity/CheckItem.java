package edu.nxu.dorm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * 检查项目。对应表 12 check_item。
 * 打分页按 category 分组、sort_no 排序渲染；max_deduct 是该项最高扣分，服务端据此做区间校验。
 */
@Entity
@Table(name = "check_item")
public class CheckItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Integer itemId;

    @Column(name = "category", nullable = false, length = 20)
    private String category;

    @Column(name = "item_name", nullable = false, length = 50)
    private String itemName;

    @Column(name = "standard_desc", nullable = false, length = 200)
    private String standardDesc;

    @Column(name = "max_deduct", nullable = false, precision = 4, scale = 1)
    private BigDecimal maxDeduct;

    @Column(name = "weight", nullable = false, precision = 3, scale = 2)
    private BigDecimal weight;

    @Column(name = "sort_no", nullable = false)
    private Integer sortNo;

    @Column(name = "status", nullable = false)
    private Byte status;

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getStandardDesc() {
        return standardDesc;
    }

    public void setStandardDesc(String standardDesc) {
        this.standardDesc = standardDesc;
    }

    public BigDecimal getMaxDeduct() {
        return maxDeduct;
    }

    public void setMaxDeduct(BigDecimal maxDeduct) {
        this.maxDeduct = maxDeduct;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public Byte getStatus() {
        return status;
    }

    public void setStatus(Byte status) {
        this.status = status;
    }
}
