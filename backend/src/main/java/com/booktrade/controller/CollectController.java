package com.booktrade.controller;

import com.booktrade.service.CollectService;
import com.booktrade.util.JwtUtil;
import com.booktrade.vo.BookVO;
import com.booktrade.vo.PageVO;
import com.booktrade.vo.ResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏控制器
 */
@RestController
@RequestMapping("/api/collect")
@RequiredArgsConstructor
public class CollectController {

    private final CollectService collectService;
    private final JwtUtil jwtUtil;

    /**
     * 添加收藏
     */
    @PostMapping("/add/{bookId}")
    public ResultVO<Void> addCollect(@RequestHeader("Authorization") String authHeader,
                                     @PathVariable Long bookId) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        collectService.addCollect(userId, bookId);
        return ResultVO.success("收藏成功", null);
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/remove/{bookId}")
    public ResultVO<Void> removeCollect(@RequestHeader("Authorization") String authHeader,
                                        @PathVariable Long bookId) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        collectService.removeCollect(userId, bookId);
        return ResultVO.success("取消收藏成功", null);
    }

    /**
     * 我的收藏
     */
    @GetMapping("/my")
    public ResultVO<PageVO<BookVO>> getMyCollects(@RequestHeader("Authorization") String authHeader,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "12") Integer size) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var collectPage = collectService.getMyCollects(userId, page, size);
        var pageVO = new PageVO<>(collectPage.getTotal(), collectPage.getPages(), collectPage.getCurrent(), collectPage.getSize(), collectPage.getRecords());
        return ResultVO.success(pageVO);
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/check/{bookId}")
    public ResultVO<Boolean> checkCollected(@RequestHeader("Authorization") String authHeader,
                                             @PathVariable Long bookId) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var collected = collectService.isCollected(userId, bookId);
        return ResultVO.success(collected);
    }
}
