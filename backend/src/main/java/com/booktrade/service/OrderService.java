package com.booktrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booktrade.dto.OrderCreateDTO;
import com.booktrade.vo.OrderVO;

/**
 * 订单服务接口
 */
public interface OrderService {

    OrderVO createOrder(Long userId, OrderCreateDTO dto);

    Page<OrderVO> getMyOrders(Long userId, Integer status, String role, Integer page, Integer size);

    void pay(Long userId, Long orderId);

    void ship(Long userId, Long orderId);

    void confirm(Long userId, Long orderId);

    void cancel(Long userId, Long orderId);

    void complete(Long userId, Long orderId);

    void refund(Long userId, Long orderId);
}