package com.booktrade.controller;

import com.booktrade.util.JwtUtil;
import com.booktrade.vo.ResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final JwtUtil jwtUtil;

    @PostMapping("/create")
    public ResultVO<Map<String, String>> createPayment(@RequestHeader("Authorization") String authHeader,
                                                        @RequestBody Map<String, Object> body) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);

        var orderId = body.get("orderId");
        var amount = body.get("amount");
        var method = body.get("method") != null ? body.get("method").toString() : "wechat";

        var paymentNo = "PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4);
        var qrUrl = "/api/payment/qrcode/" + paymentNo;

        return ResultVO.success("创建支付订单成功", Map.of(
                "paymentNo", paymentNo,
                "qrUrl", qrUrl,
                "orderId", String.valueOf(orderId),
                "amount", String.valueOf(amount),
                "method", method,
                "status", "pending"
        ));
    }

    @GetMapping("/qrcode/{paymentNo}")
    public ResultVO<Map<String, String>> getQRCode(@PathVariable String paymentNo) {
        return ResultVO.success(Map.of(
                "paymentNo", paymentNo,
                "wechatUrl", "weixin://wxpay/bizpayurl?pr=" + paymentNo,
                "alipayUrl", "alipays://platformapi/startapp?appId=20000067&url=" + paymentNo,
                "amount", "0.00",
                "status", "pending"
        ));
    }

    @PostMapping("/callback")
    public ResultVO<Void> paymentCallback(@RequestBody Map<String, String> body) {
        var paymentNo = body.get("paymentNo");
        var status = body.get("status");
        System.out.println("支付回调: paymentNo=" + paymentNo + ", status=" + status);
        return ResultVO.success("回调处理成功", null);
    }
}
