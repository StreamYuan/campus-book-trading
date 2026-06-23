package com.booktrade.service;

import com.booktrade.entity.Category;
import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {

    List<Category> listAll();

    void add(Category category);

    void update(Category category);

    void delete(Long id);
}