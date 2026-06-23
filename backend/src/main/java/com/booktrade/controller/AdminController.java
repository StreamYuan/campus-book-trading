package com.booktrade.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booktrade.entity.Book;
import com.booktrade.entity.Category;
import com.booktrade.entity.Order;
import com.booktrade.entity.User;
import com.booktrade.mapper.BookMapper;
import com.booktrade.mapper.OrderMapper;
import com.booktrade.mapper.UserMapper;
import com.booktrade.service.CategoryService;
import com.booktrade.vo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final BookMapper bookMapper;
    private final OrderMapper orderMapper;
    private final CategoryService categoryService;

    @GetMapping("/user/list")
    public ResultVO<PageVO<UserVO>> getUserList(@RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer size,
                                                 @RequestParam(required = false) String keyword) {
        var queryWrapper = new LambdaQueryWrapper<User>();
        if (keyword != null && !keyword.isBlank()) {
            queryWrapper.like(User::getUsername, keyword);
        }
        queryWrapper.orderByDesc(User::getCreateTime);

        var userPage = userMapper.selectPage(new Page<>(page, size), queryWrapper);
        var records = userPage.getRecords().stream().map(user -> {
            var vo = new UserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setPhone(user.getPhone());
            vo.setAvatar(user.getAvatar());
            vo.setCreditScore(user.getCreditScore());
            vo.setRole(user.getRole());
            vo.setStatus(user.getStatus());
            vo.setCreateTime(user.getCreateTime());
            return vo;
        }).toList();

        var pageVO = new PageVO<>(userPage.getTotal(), userPage.getPages(), userPage.getCurrent(), userPage.getSize(), records);
        return ResultVO.success(pageVO);
    }

    @PutMapping("/user/{id}/status")
    public ResultVO<Void> updateUserStatus(@PathVariable Long id,
                                           @RequestBody Map<String, Integer> body) {
        var status = body.get("status");
        if (status == null) {
            return ResultVO.error("状态不能为空");
        }
        var user = userMapper.selectById(id);
        if (user == null) {
            return ResultVO.error("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return ResultVO.success("操作成功", null);
    }

    @GetMapping("/book/list")
    public ResultVO<PageVO<BookVO>> getBookAuditList(@RequestParam(defaultValue = "1") Integer page,
                                                      @RequestParam(defaultValue = "10") Integer size,
                                                      @RequestParam(required = false) Integer status) {
        var queryWrapper = new LambdaQueryWrapper<Book>();
        if (status != null) {
            queryWrapper.eq(Book::getStatus, status);
        }
        queryWrapper.orderByDesc(Book::getCreateTime);

        var bookPage = bookMapper.selectPage(new Page<>(page, size), queryWrapper);
        var records = bookPage.getRecords().stream().map(book -> {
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
            var seller = userMapper.selectById(book.getUserId());
            if (seller != null) {
                vo.setSellerName(seller.getUsername());
            }
            return vo;
        }).toList();

        var pageVO = new PageVO<>(bookPage.getTotal(), bookPage.getPages(), bookPage.getCurrent(), bookPage.getSize(), records);
        return ResultVO.success(pageVO);
    }

    @PutMapping("/book/{id}/audit")
    public ResultVO<Void> auditBook(@PathVariable Long id,
                                    @RequestBody Map<String, Integer> body) {
        var status = body.get("status");
        if (status == null) {
            return ResultVO.error("审核状态不能为空");
        }
        var book = bookMapper.selectById(id);
        if (book == null) {
            return ResultVO.error("图书不存在");
        }
        book.setStatus(status);
        bookMapper.updateById(book);
        return ResultVO.success("审核完成", null);
    }

    @GetMapping("/order/list")
    public ResultVO<PageVO<OrderVO>> getOrderList(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer size,
                                                   @RequestParam(required = false) Integer status) {
        var queryWrapper = new LambdaQueryWrapper<Order>();
        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }
        queryWrapper.orderByDesc(Order::getCreateTime);

        var orderPage = orderMapper.selectPage(new Page<>(page, size), queryWrapper);
        var records = orderPage.getRecords().stream().map(order -> {
            var vo = new OrderVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setBuyerId(order.getBuyerId());
            vo.setSellerId(order.getSellerId());
            vo.setBookId(order.getBookId());
            vo.setAmount(order.getAmount());
            vo.setStatus(order.getStatus());
            vo.setCreateTime(order.getCreateTime());
            vo.setUpdateTime(order.getUpdateTime());

            var buyer = userMapper.selectById(order.getBuyerId());
            if (buyer != null) {
                vo.setBuyerName(buyer.getUsername());
            }
            var seller = userMapper.selectById(order.getSellerId());
            if (seller != null) {
                vo.setSellerName(seller.getUsername());
            }
            var book = bookMapper.selectById(order.getBookId());
            if (book != null) {
                vo.setBookName(book.getBookName());
                vo.setBookCover(book.getCoverImg());
            }
            return vo;
        }).toList();

        var pageVO = new PageVO<>(orderPage.getTotal(), orderPage.getPages(), orderPage.getCurrent(), orderPage.getSize(), records);
        return ResultVO.success(pageVO);
    }

    @GetMapping("/statistics")
    public ResultVO<StatisticsVO> getStatistics() {
        var vo = new StatisticsVO();
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setTotalBooks(bookMapper.selectCount(null));
        vo.setTotalOrders(orderMapper.selectCount(null));

        var allOrders = orderMapper.selectList(null);
        var totalAmount = allOrders.stream()
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalAmount(totalAmount);

        var todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        var todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        var todayOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCreateTime, todayStart)
                        .le(Order::getCreateTime, todayEnd));
        vo.setTodayDealCount((long) todayOrders.size());
        var todayAmount = todayOrders.stream()
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTodayAmount(todayAmount);

        vo.setMonthlyStats(new ArrayList<>());

        return ResultVO.success(vo);
    }

    @PostMapping("/category")
    public ResultVO<Void> addCategory(@RequestBody Category category) {
        categoryService.add(category);
        return ResultVO.success("添加成功", null);
    }

    @PutMapping("/category/{id}")
    public ResultVO<Void> updateCategory(@PathVariable Long id,
                                         @RequestBody Category category) {
        category.setId(id);
        categoryService.update(category);
        return ResultVO.success("修改成功", null);
    }

    @DeleteMapping("/category/{id}")
    public ResultVO<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return ResultVO.success("删除成功", null);
    }
}
