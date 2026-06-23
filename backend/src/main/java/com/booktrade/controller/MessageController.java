package com.booktrade.controller;

import com.booktrade.dto.MessageSendDTO;
import com.booktrade.service.MessageService;
import com.booktrade.util.JwtUtil;
import com.booktrade.vo.ConversationVO;
import com.booktrade.vo.MessageVO;
import com.booktrade.vo.ResultVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final JwtUtil jwtUtil;

    @PostMapping("/send")
    public ResultVO<Void> sendMessage(@RequestHeader("Authorization") String authHeader,
                                      @Valid @RequestBody MessageSendDTO dto) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        messageService.sendMessage(userId, dto);
        return ResultVO.success("发送成功", null);
    }

    @GetMapping("/conversations")
    public ResultVO<List<ConversationVO>> getConversations(@RequestHeader("Authorization") String authHeader) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var list = messageService.getConversationList(userId);
        return ResultVO.success(list);
    }

    @GetMapping("/chat/{partnerId}")
    public ResultVO<List<MessageVO>> getChatMessages(@RequestHeader("Authorization") String authHeader,
                                                      @PathVariable Long partnerId) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        messageService.markAsRead(userId, partnerId);
        var list = messageService.getMessagesWithPartner(userId, partnerId);
        return ResultVO.success(list);
    }

    @GetMapping("/notifications")
    public ResultVO<List<MessageVO>> getNotifications(@RequestHeader("Authorization") String authHeader) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var list = messageService.getSystemNotifications(userId);
        return ResultVO.success(list);
    }

    @GetMapping("/unread-count")
    public ResultVO<Long> getUnreadCount(@RequestHeader("Authorization") String authHeader) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var count = messageService.getUnreadCount(userId);
        return ResultVO.success(count);
    }

    @PutMapping("/read/{id}")
    public ResultVO<Void> markSingleRead(@RequestHeader("Authorization") String authHeader,
                                          @PathVariable Long id) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        messageService.markSingleRead(userId, id);
        return ResultVO.success("已标记为已读", null);
    }
}
