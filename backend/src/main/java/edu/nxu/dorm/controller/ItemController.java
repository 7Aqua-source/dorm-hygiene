package edu.nxu.dorm.controller;

import edu.nxu.dorm.common.Result;
import edu.nxu.dorm.entity.CheckItem;
import edu.nxu.dorm.service.ItemService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 检查项查询：API-12，支持按类别（床铺/地面/桌面/卫生间/安全隐患）条件查询。
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public Result<List<CheckItem>> list(@RequestParam(required = false) String category) {
        return Result.ok(itemService.list(category));
    }
}
