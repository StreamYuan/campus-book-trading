package com.booktrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booktrade.dto.BookPublishDTO;
import com.booktrade.dto.BookSearchDTO;
import com.booktrade.vo.BookVO;
import java.util.List;

/**
 * 图书服务接口
 */
public interface BookService {

    /**
     * 发布图书
     */
    void publish(Long userId, BookPublishDTO dto);

    /**
     * 获取图书列表（分页+搜索）
     */
    Page<BookVO> getBookList(BookSearchDTO dto);

    /**
     * 获取图书详情
     */
    BookVO getBookById(Long id);

    /**
     * 修改图书
     */
    void updateBook(Long userId, Long bookId, BookPublishDTO dto);

    /**
     * 修改图书状态
     */
    void updateBookStatus(Long userId, Long bookId, Integer status);

    /**
     * 获取热门图书
     */
    List<BookVO> getHotBooks();

    /**
     * 获取我的图书
     */
    Page<BookVO> getMyBooks(Long userId, Integer page, Integer size);
}