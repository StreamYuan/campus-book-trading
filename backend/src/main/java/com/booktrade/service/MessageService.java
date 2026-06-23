package com.booktrade.service;

import com.booktrade.dto.MessageSendDTO;
import com.booktrade.vo.ConversationVO;
import com.booktrade.vo.MessageVO;

import java.util.List;

public interface MessageService {

    void sendMessage(Long fromUserId, MessageSendDTO dto);

    List<ConversationVO> getConversationList(Long userId);

    List<MessageVO> getMessagesWithPartner(Long userId, Long partnerId);

    List<MessageVO> getSystemNotifications(Long userId);

    void markAsRead(Long userId, Long partnerId);

    void markSingleRead(Long userId, Long messageId);

    Long getUnreadCount(Long userId);

    void sendSystemNotification(Long toUserId, String title, String content, Long relatedId);
}
