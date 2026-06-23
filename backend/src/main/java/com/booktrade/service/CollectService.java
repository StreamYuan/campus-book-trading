package com.booktrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booktrade.vo.BookVO;

/**
 * 收藏服务接口
 */
public interface CollectService {

    void addCollect(Long userId, Long bookId);

    void removeCollect(Long userId, Long bookId);

    Page<BookVO> getMyCollects(Long userId, Integer page, Integer size);

    boolean isCollected(Long userId, Long bookId);
}