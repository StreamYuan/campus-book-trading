package com.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booktrade.dto.BookPublishDTO;
import com.booktrade.dto.BookSearchDTO;
import com.booktrade.entity.Book;
import com.booktrade.entity.Category;
import com.booktrade.entity.User;
import com.booktrade.mapper.BookMapper;
import com.booktrade.mapper.CategoryMapper;
import com.booktrade.mapper.UserMapper;
import com.booktrade.service.BookService;
import com.booktrade.vo.BookVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 图书服务实现
 */
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;

    @Override
    public void publish(Long userId, BookPublishDTO dto) {
        var book = new Book();
        book.setUserId(userId);
        book.setBookName(dto.getBookName());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setPublisher(dto.getPublisher());
        book.setCategoryId(dto.getCategoryId());
        book.setOriginalPrice(dto.getOriginalPrice());
        book.setSellPrice(dto.getSellPrice());
        book.setQuality(dto.getQuality());
        book.setCoverImg(dto.getCoverImg());
        book.setDescription(dto.getDescription());
        book.setStatus(0); // 待审核
        book.setViewCount(0);
        book.setCreateTime(LocalDateTime.now());
        book.setUpdateTime(LocalDateTime.now());
        bookMapper.insert(book);
    }

    @Override
    public Page<BookVO> getBookList(BookSearchDTO dto) {
        var queryWrapper = new LambdaQueryWrapper<Book>();
        // 只查询上架的图书
        queryWrapper.eq(Book::getStatus, 1);

        if (StringUtils.hasText(dto.getKeyword())) {
            queryWrapper.and(w -> w
                    .like(Book::getBookName, dto.getKeyword())
                    .or()
                    .like(Book::getAuthor, dto.getKeyword()));
        }
        if (dto.getCategoryId() != null) {
            queryWrapper.eq(Book::getCategoryId, dto.getCategoryId());
        }
        if (dto.getMinPrice() != null) {
            queryWrapper.ge(Book::getSellPrice, dto.getMinPrice());
        }
        if (dto.getMaxPrice() != null) {
            queryWrapper.le(Book::getSellPrice, dto.getMaxPrice());
        }
        if (dto.getQuality() != null) {
            queryWrapper.eq(Book::getQuality, dto.getQuality());
        }

        var sort = dto.getSort();
        if ("price_asc".equals(sort)) {
            queryWrapper.orderByAsc(Book::getSellPrice);
        } else if ("price_desc".equals(sort)) {
            queryWrapper.orderByDesc(Book::getSellPrice);
        } else if ("hot".equals(sort)) {
            queryWrapper.orderByDesc(Book::getViewCount);
        } else {
            queryWrapper.orderByDesc(Book::getCreateTime);
        }

        var page = new Page<Book>(dto.getPage(), dto.getSize());
        var bookPage = bookMapper.selectPage(page, queryWrapper);

        return convertToBookVOPage(bookPage);
    }

    @Override
    public BookVO getBookById(Long id) {
        var book = bookMapper.selectById(id);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        // 浏览量+1
        book.setViewCount(book.getViewCount() + 1);
        bookMapper.updateById(book);

        return convertToBookVO(book);
    }

    @Override
    public void updateBook(Long userId, Long bookId, BookPublishDTO dto) {
        var book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (!book.getUserId().equals(userId)) {
            throw new RuntimeException("无权修改此图书");
        }
        book.setBookName(dto.getBookName());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setPublisher(dto.getPublisher());
        book.setCategoryId(dto.getCategoryId());
        book.setOriginalPrice(dto.getOriginalPrice());
        book.setSellPrice(dto.getSellPrice());
        book.setQuality(dto.getQuality());
        book.setCoverImg(dto.getCoverImg());
        book.setDescription(dto.getDescription());
        book.setUpdateTime(LocalDateTime.now());
        bookMapper.updateById(book);
    }

    @Override
    public void updateBookStatus(Long userId, Long bookId, Integer status) {
        var book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (!book.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此图书");
        }
        book.setStatus(status);
        book.setUpdateTime(LocalDateTime.now());
        bookMapper.updateById(book);
    }

    @Override
    public List<BookVO> getHotBooks() {
        var queryWrapper = new LambdaQueryWrapper<Book>()
                .eq(Book::getStatus, 1)
                .orderByDesc(Book::getViewCount)
                .last("LIMIT 10");
        var list = bookMapper.selectList(queryWrapper);
        return list.stream().map(this::convertToBookVO).toList();
    }

    @Override
    public Page<BookVO> getMyBooks(Long userId, Integer page, Integer size) {
        var queryWrapper = new LambdaQueryWrapper<Book>()
                .eq(Book::getUserId, userId)
                .orderByDesc(Book::getCreateTime);
        var bookPage = bookMapper.selectPage(new Page<>(page, size), queryWrapper);
        return convertToBookVOPage(bookPage);
    }

    /**
     * 转换分页数据
     */
    private Page<BookVO> convertToBookVOPage(Page<Book> bookPage) {
        var records = bookPage.getRecords().stream().map(this::convertToBookVO).toList();
        var voPage = new Page<BookVO>(bookPage.getCurrent(), bookPage.getSize(), bookPage.getTotal());
        voPage.setRecords(records);
        return voPage;
    }

    /**
     * 转换实体到VO
     */
    private BookVO convertToBookVO(Book book) {
        var vo = new BookVO();
        vo.setId(book.getId());
        vo.setUserId(book.getUserId());
        vo.setBookName(book.getBookName());
        vo.setAuthor(book.getAuthor());
        vo.setIsbn(book.getIsbn());
        vo.setPublisher(book.getPublisher());
        vo.setCategoryId(book.getCategoryId());
        vo.setOriginalPrice(book.getOriginalPrice());
        vo.setSellPrice(book.getSellPrice());
        vo.setQuality(book.getQuality());
        vo.setCoverImg(book.getCoverImg());
        vo.setDescription(book.getDescription());
        vo.setStatus(book.getStatus());
        vo.setViewCount(book.getViewCount());
        vo.setCreateTime(book.getCreateTime());

        // 获取分类名称
        var category = categoryMapper.selectById(book.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        // 获取卖家名称
        var user = userMapper.selectById(book.getUserId());
        if (user != null) {
            vo.setSellerName(user.getUsername());
        }

        return vo;
    }
}