package com.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booktrade.entity.Book;
import com.booktrade.entity.Collect;
import com.booktrade.entity.User;
import com.booktrade.mapper.BookMapper;
import com.booktrade.mapper.CollectMapper;
import com.booktrade.mapper.UserMapper;
import com.booktrade.service.CollectService;
import com.booktrade.vo.BookVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * 收藏服务实现
 */
@Service
@RequiredArgsConstructor
public class CollectServiceImpl implements CollectService {

    private final CollectMapper collectMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    @Override
    public void addCollect(Long userId, Long bookId) {
        // 检查是否已收藏
        var exist = collectMapper.selectOne(
                new LambdaQueryWrapper<Collect>()
                        .eq(Collect::getUserId, userId)
                        .eq(Collect::getBookId, bookId));
        if (exist != null) {
            throw new RuntimeException("已收藏该图书");
        }

        var collect = new Collect();
        collect.setUserId(userId);
        collect.setBookId(bookId);
        collect.setCreateTime(LocalDateTime.now());
        collectMapper.insert(collect);
    }

    @Override
    public void removeCollect(Long userId, Long bookId) {
        collectMapper.delete(
                new LambdaQueryWrapper<Collect>()
                        .eq(Collect::getUserId, userId)
                        .eq(Collect::getBookId, bookId));
    }

    @Override
    public Page<BookVO> getMyCollects(Long userId, Integer page, Integer size) {
        var collectPage = collectMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<Collect>()
                        .eq(Collect::getUserId, userId)
                        .orderByDesc(Collect::getCreateTime));

        var records = collectPage.getRecords().stream().map(collect -> {
            var book = bookMapper.selectById(collect.getBookId());
            if (book == null) return null;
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
            var user = userMapper.selectById(book.getUserId());
            if (user != null) {
                vo.setSellerName(user.getUsername());
            }
            return vo;
        }).filter(vo -> vo != null).toList();

        var voPage = new Page<BookVO>(collectPage.getCurrent(), collectPage.getSize(), collectPage.getTotal());
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    public boolean isCollected(Long userId, Long bookId) {
        var exist = collectMapper.selectOne(
                new LambdaQueryWrapper<Collect>()
                        .eq(Collect::getUserId, userId)
                        .eq(Collect::getBookId, bookId));
        return exist != null;
    }
}