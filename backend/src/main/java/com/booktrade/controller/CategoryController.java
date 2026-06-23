package com.booktrade.controller;

import com.booktrade.entity.Category;
import com.booktrade.service.CategoryService;
import com.booktrade.vo.ResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 获取所有分类
     */
    @GetMapping("/list")
    public ResultVO<List<Category>> listAll() {
        var list = categoryService.listAll();
        return ResultVO.success(list);
    }
}