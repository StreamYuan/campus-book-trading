package com.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.booktrade.dto.CommentAddDTO;
import com.booktrade.entity.Comment;
import com.booktrade.entity.Order;
import com.booktrade.mapper.CommentMapper;
import com.booktrade.mapper.OrderMapper;
import com.booktrade.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论服务实现
 */
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final OrderMapper orderMapper;

    @Override
    public void addComment(Long userId, CommentAddDTO dto) {
        // 验证订单是否属于该用户
        var order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId)) {
            throw new RuntimeException("无权评论此订单");
        }
        if (order.getStatus() != 3 && order.getStatus() != 4) {
            throw new RuntimeException("订单未完成，无法评论");
        }

        var comment = new Comment();
        comment.setOrderId(dto.getOrderId());
        comment.setUserId(userId);
        comment.setBookId(dto.getBookId());
        comment.setContent(dto.getContent());
        comment.setRating(dto.getRating());
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
    }

    @Override
    public List<Comment> getBookComments(Long bookId) {
        return commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getBookId, bookId)
                        .orderByDesc(Comment::getCreateTime));
    }
}