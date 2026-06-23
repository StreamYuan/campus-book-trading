package com.booktrade.controller;

import com.booktrade.dto.CommentAddDTO;
import com.booktrade.entity.Comment;
import com.booktrade.service.CommentService;
import com.booktrade.util.JwtUtil;
import com.booktrade.vo.ResultVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final JwtUtil jwtUtil;

    /**
     * 添加评论
     */
    @PostMapping("/add")
    public ResultVO<Void> addComment(@RequestHeader("Authorization") String authHeader,
                                     @Valid @RequestBody CommentAddDTO dto) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        commentService.addComment(userId, dto);
        return ResultVO.success("评价成功", null);
    }

    /**
     * 获取图书评论列表
     */
    @GetMapping("/book/{bookId}")
    public ResultVO<List<Comment>> getBookComments(@PathVariable Long bookId) {
        var list = commentService.getBookComments(bookId);
        return ResultVO.success(list);
    }
}
