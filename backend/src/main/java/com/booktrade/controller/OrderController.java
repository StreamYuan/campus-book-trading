package com.booktrade.controller;

import com.booktrade.dto.OrderCreateDTO;
import com.booktrade.service.OrderService;
import com.booktrade.util.JwtUtil;
import com.booktrade.vo.OrderVO;
import com.booktrade.vo.PageVO;
import com.booktrade.vo.ResultVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final JwtUtil jwtUtil;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public ResultVO<OrderVO> create(@RequestHeader("Authorization") String authHeader,
                                    @Valid @RequestBody OrderCreateDTO dto) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var orderVO = orderService.createOrder(userId, dto);
        return ResultVO.success("下单成功", orderVO);
    }

    /**
     * 我的订单
     */
    @GetMapping("/my")
    public ResultVO<PageVO<OrderVO>> getMyOrders(@RequestHeader("Authorization") String authHeader,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) String role,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer size) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var orderPage = orderService.getMyOrders(userId, status, role, page, size);
        var pageVO = new PageVO<>(orderPage.getTotal(), orderPage.getPages(), orderPage.getCurrent(), orderPage.getSize(), orderPage.getRecords());
        return ResultVO.success(pageVO);
    }

    /**
     * 模拟支付
     */
    @PutMapping("/{id}/pay")
    public ResultVO<Void> pay(@RequestHeader("Authorization") String authHeader,
                              @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        orderService.pay(userId, id);
        return ResultVO.success("支付成功", null);
    }

    /**
     * 卖家发货
     */
    @PutMapping("/{id}/ship")
    public ResultVO<Void> ship(@RequestHeader("Authorization") String authHeader,
                               @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        orderService.ship(userId, id);
        return ResultVO.success("发货成功", null);
    }

    /**
     * 确认收货
     */
    @PutMapping("/{id}/confirm")
    public ResultVO<Void> confirm(@RequestHeader("Authorization") String authHeader,
                                  @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        orderService.confirm(userId, id);
        return ResultVO.success("确认收货成功", null);
    }

    /**
     * 取消订单
     */
    @PutMapping("/{id}/cancel")
    public ResultVO<Void> cancel(@RequestHeader("Authorization") String authHeader,
                                 @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        orderService.cancel(userId, id);
        return ResultVO.success("订单已取消", null);
    }

    @PutMapping("/{id}/complete")
    public ResultVO<Void> complete(@RequestHeader("Authorization") String authHeader,
                                   @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        orderService.complete(userId, id);
        return ResultVO.success("交易完成", null);
    }

    @PutMapping("/{id}/refund")
    public ResultVO<Void> refund(@RequestHeader("Authorization") String authHeader,
                                 @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        orderService.refund(userId, id);
        return ResultVO.success("退款申请已提交", null);
    }
}
