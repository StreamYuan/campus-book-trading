package com.booktrade.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booktrade.entity.*;
import com.booktrade.mapper.*;
import com.booktrade.util.JwtUtil;
import com.booktrade.vo.PageVO;
import com.booktrade.vo.ResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/social")
@RequiredArgsConstructor
public class SocialController {

    private final WantedPostMapper wantedPostMapper;
    private final PriceAlertMapper priceAlertMapper;
    private final BrowseHistoryMapper browseHistoryMapper;
    private final RatingMapper ratingMapper;
    private final JwtUtil jwtUtil;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    private Long getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(token);
    }

    @PostMapping("/wanted")
    public ResultVO<Void> createWanted(@RequestHeader("Authorization") String authHeader,
                                       @RequestBody WantedPost post) {
        Long userId = getUserId(authHeader);
        post.setUserId(userId);
        post.setStatus(0);
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        wantedPostMapper.insert(post);
        return ResultVO.success();
    }

    @GetMapping("/wanted/list")
    public ResultVO<PageVO<WantedPost>> listWanted(@RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "10") Integer size) {
        Page<WantedPost> p = new Page<>(page, size);
        Page<WantedPost> result = wantedPostMapper.selectPage(p,
                new LambdaQueryWrapper<WantedPost>().eq(WantedPost::getStatus, 0).orderByDesc(WantedPost::getCreateTime));
        PageVO<WantedPost> pageVO = new PageVO<>();
        pageVO.setTotal(result.getTotal());
        pageVO.setRecords(result.getRecords());
        pageVO.setCurrent(result.getCurrent());
        pageVO.setSize(result.getSize());
        pageVO.setPages(result.getPages());
        return ResultVO.success(pageVO);
    }

    @PostMapping("/alert")
    public ResultVO<Void> setPriceAlert(@RequestHeader("Authorization") String authHeader,
                                        @RequestBody PriceAlert alert) {
        Long userId = getUserId(authHeader);
        alert.setUserId(userId);
        alert.setIsActive(1);
        alert.setCreateTime(LocalDateTime.now());
        priceAlertMapper.insert(alert);
        return ResultVO.success();
    }

    @GetMapping("/alert/check")
    public ResultVO<Boolean> checkAlert(@RequestHeader("Authorization") String authHeader,
                                        @RequestParam Long bookId) {
        Long userId = getUserId(authHeader);
        var existing = priceAlertMapper.selectList(
                new LambdaQueryWrapper<PriceAlert>()
                        .eq(PriceAlert::getUserId, userId)
                        .eq(PriceAlert::getBookId, bookId)
                        .eq(PriceAlert::getIsActive, 1));
        return ResultVO.success(!existing.isEmpty());
    }

    @PostMapping("/browse")
    public ResultVO<Void> recordBrowse(@RequestHeader("Authorization") String authHeader,
                                       @RequestBody BrowseHistory history) {
        Long userId = getUserId(authHeader);
        history.setUserId(userId);
        history.setBrowseTime(LocalDateTime.now());
        browseHistoryMapper.insert(history);
        return ResultVO.success();
    }

    @GetMapping("/browse/list")
    public ResultVO<List<BrowseHistory>> browseList(@RequestHeader("Authorization") String authHeader) {
        Long userId = getUserId(authHeader);
        var list = browseHistoryMapper.selectList(
                new LambdaQueryWrapper<BrowseHistory>()
                        .eq(BrowseHistory::getUserId, userId)
                        .orderByDesc(BrowseHistory::getBrowseTime)
                        .last("LIMIT 20"));
        return ResultVO.success(list);
    }

    @PostMapping("/rating")
    public ResultVO<Void> addRating(@RequestHeader("Authorization") String authHeader,
                                    @RequestBody Rating rating) {
        Long userId = getUserId(authHeader);
        rating.setRaterId(userId);
        rating.setCreateTime(LocalDateTime.now());
        ratingMapper.insert(rating);
        return ResultVO.success();
    }

    @GetMapping("/rating/user/{userId}")
    public ResultVO<List<Rating>> userRatings(@PathVariable Long userId) {
        var list = ratingMapper.selectList(
                new LambdaQueryWrapper<Rating>()
                        .eq(Rating::getRatedUserId, userId)
                        .orderByDesc(Rating::getCreateTime));
        return ResultVO.success(list);
    }
}
