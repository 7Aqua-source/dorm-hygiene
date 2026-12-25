package edu.nxu.dorm.service;

import edu.nxu.dorm.entity.CheckItem;
import edu.nxu.dorm.repository.CheckItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 检查项查询（F20）：按类别条件查询启用项，供打分页渲染评分项组件。
 */
@Service
public class ItemService {

    private final CheckItemRepository itemRepository;

    public ItemService(CheckItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<CheckItem> list(String category) {
        if (category == null || category.isBlank()) {
            return itemRepository.findByStatusOrderBySortNoAsc((byte) 1);
        }
        return itemRepository.findByCategoryAndStatusOrderBySortNoAsc(category.trim(), (byte) 1);
    }
}
