package edu.nxu.dorm.repository;

import edu.nxu.dorm.entity.CheckItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 检查项仓储：按类别条件查询（派生查询），类别为空时按全部启用项返回。
 */
public interface CheckItemRepository extends JpaRepository<CheckItem, Integer> {

    List<CheckItem> findByStatusOrderBySortNoAsc(Byte status);

    List<CheckItem> findByCategoryAndStatusOrderBySortNoAsc(String category, Byte status);
}
