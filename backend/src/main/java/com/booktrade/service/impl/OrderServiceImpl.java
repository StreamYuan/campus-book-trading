package com.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booktrade.dto.OrderCreateDTO;
import com.booktrade.entity.Book;
import com.booktrade.entity.Order;
import com.booktrade.entity.User;
import com.booktrade.mapper.BookMapper;
import com.booktrade.mapper.OrderMapper;
import com.booktrade.mapper.UserMapper;
import com.booktrade.service.MessageService;
import com.booktrade.service.OrderService;
import com.booktrade.service.UserService;
import com.booktrade.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final MessageService messageService;

    @Override
    @Transactional
    public OrderVO createOrder(Long userId, OrderCreateDTO dto) {
        var book = bookMapper.selectById(dto.getBookId());
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (book.getStatus() != 1) {
            throw new RuntimeException("该图书已下架或已售出");
        }
        if (book.getUserId().equals(userId)) {
            throw new RuntimeException("不能购买自己的图书");
        }

        var order = new Order();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        order.setBuyerId(userId);
        order.setSellerId(book.getUserId());
        order.setBookId(book.getId());
        order.setAmount(book.getSellPrice());
        order.setStatus(0); // 待付款
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);

        return convertToOrderVO(order);
    }

    @Override
    public Page<OrderVO> getMyOrders(Long userId, Integer status, String role, Integer page, Integer size) {
        var queryWrapper = new LambdaQueryWrapper<Order>();

        if ("buyer".equals(role)) {
            queryWrapper.eq(Order::getBuyerId, userId);
        } else if ("seller".equals(role)) {
            queryWrapper.eq(Order::getSellerId, userId);
        } else {
            queryWrapper.and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId));
        }

        queryWrapper.orderByDesc(Order::getCreateTime);

        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }

        var orderPage = orderMapper.selectPage(new Page<>(page, size), queryWrapper);
        var records = orderPage.getRecords().stream().map(this::convertToOrderVO).toList();
        var voPage = new Page<OrderVO>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    @Transactional
    public void pay(Long userId, Long orderId) {
        var order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setStatus(1);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        var book = bookMapper.selectById(order.getBookId());
        if (book != null && book.getStatus() == 1) {
            book.setStatus(2);
            book.setUpdateTime(LocalDateTime.now());
            bookMapper.updateById(book);
        }

        var bookName = book != null ? book.getBookName() : "未知图书";
        messageService.sendSystemNotification(order.getSellerId(),
                "订单已付款", "您的图书《" + bookName + "》已被购买，订单号：" + order.getOrderNo() + "，请尽快发货。", order.getId());
    }

    @Override
    @Transactional
    public void ship(Long userId, Long orderId) {
        var order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getSellerId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setStatus(2);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        var book = bookMapper.selectById(order.getBookId());
        var bookName = book != null ? book.getBookName() : "未知图书";
        messageService.sendSystemNotification(order.getBuyerId(),
                "订单已发货", "您购买的《" + bookName + "》已发货，订单号：" + order.getOrderNo() + "，请注意查收。", order.getId());
    }

    @Override
    @Transactional
    public void confirm(Long userId, Long orderId) {
        var order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() != 2) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setStatus(3);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        var book = bookMapper.selectById(order.getBookId());
        var bookName = book != null ? book.getBookName() : "未知图书";
        messageService.sendSystemNotification(order.getSellerId(),
                "买家已收货", "您的图书《" + bookName + "》买家已确认收货，订单号：" + order.getOrderNo() + "。", order.getId());
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long orderId) {
        var order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getStatus() == 4 || order.getStatus() == 5) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setStatus(5); // 已取消
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 恢复图书为上架状态
        var book = bookMapper.selectById(order.getBookId());
        if (book != null && book.getStatus() == 2) {
            book.setStatus(1);
            book.setUpdateTime(LocalDateTime.now());
            bookMapper.updateById(book);
        }
    }

    @Override
    @Transactional
    public void complete(Long userId, Long orderId) {
        var order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getBuyerId().equals(userId)) throw new RuntimeException("无权操作此订单");
        if (order.getStatus() != 3) throw new RuntimeException("请先确认收货");
        order.setStatus(4);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        userService.updateCreditScore(order.getBuyerId(), 10);
        userService.updateCreditScore(order.getSellerId(), 10);

        var book = bookMapper.selectById(order.getBookId());
        var bookName = book != null ? book.getBookName() : "未知图书";
        messageService.sendSystemNotification(order.getBuyerId(),
                "交易完成", "订单《" + bookName + "》交易已完成，信用分+10。", order.getId());
        messageService.sendSystemNotification(order.getSellerId(),
                "交易完成", "订单《" + bookName + "》交易已完成，信用分+10。", order.getId());
    }

    @Override
    @Transactional
    public void refund(Long userId, Long orderId) {
        var order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getBuyerId().equals(userId)) throw new RuntimeException("只有买家可以申请退款");
        if (order.getStatus() != 2 && order.getStatus() != 3) throw new RuntimeException("当前状态不支持退款");
        order.setStatus(5);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        var book = bookMapper.selectById(order.getBookId());
        if (book != null && book.getStatus() == 2) {
            book.setStatus(1);
            book.setUpdateTime(LocalDateTime.now());
            bookMapper.updateById(book);
        }
        userService.updateCreditScore(order.getBuyerId(), -5);
        userService.updateCreditScore(order.getSellerId(), -20);

        var bookName = book != null ? book.getBookName() : "未知图书";
        messageService.sendSystemNotification(order.getBuyerId(),
                "退款成功", "订单《" + bookName + "》已退款，信用分-5。", order.getId());
        messageService.sendSystemNotification(order.getSellerId(),
                "订单退款", "您的图书《" + bookName + "》已被退款，信用分-20。", order.getId());
    }

    /**
     * 转换订单到VO
     */
    private OrderVO convertToOrderVO(Order order) {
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

        // 获取买家名称
        var buyer = userMapper.selectById(order.getBuyerId());
        if (buyer != null) {
            vo.setBuyerName(buyer.getUsername());
        }

        // 获取卖家名称
        var seller = userMapper.selectById(order.getSellerId());
        if (seller != null) {
            vo.setSellerName(seller.getUsername());
        }

        // 获取图书信息
        var book = bookMapper.selectById(order.getBookId());
        if (book != null) {
            vo.setBookName(book.getBookName());
            vo.setBookCover(book.getCoverImg());
        }

        return vo;
    }
}