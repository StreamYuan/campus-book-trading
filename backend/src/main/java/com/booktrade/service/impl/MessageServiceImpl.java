package com.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.booktrade.dto.MessageSendDTO;
import com.booktrade.entity.Message;
import com.booktrade.entity.User;
import com.booktrade.mapper.MessageMapper;
import com.booktrade.mapper.UserMapper;
import com.booktrade.service.MessageService;
import com.booktrade.vo.ConversationVO;
import com.booktrade.vo.MessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;
    private final UserMapper userMapper;

    @Override
    public void sendMessage(Long fromUserId, MessageSendDTO dto) {
        Long toUserId = dto.getToUserId();
        if (toUserId == null && dto.getToUsername() != null) {
            var toUser = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getToUsername()));
            if (toUser == null) {
                throw new RuntimeException("用户不存在");
            }
            toUserId = toUser.getId();
        }
        if (toUserId == null) {
            throw new RuntimeException("接收者不能为空");
        }
        if (toUserId.equals(fromUserId)) {
            throw new RuntimeException("不能给自己发消息");
        }

        var message = new Message();
        message.setType(0);
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(dto.getContent());
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public List<ConversationVO> getConversationList(Long userId) {
        var allMessages = messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .and(w -> w.eq(Message::getFromUserId, userId).or().eq(Message::getToUserId, userId))
                        .eq(Message::getType, 0)
                        .orderByDesc(Message::getCreateTime));

        Map<Long, List<Message>> groupedByPartner = new LinkedHashMap<>();
        for (var msg : allMessages) {
            Long partnerId = msg.getFromUserId().equals(userId) ? msg.getToUserId() : msg.getFromUserId();
            groupedByPartner.computeIfAbsent(partnerId, k -> new ArrayList<>()).add(msg);
        }

        List<ConversationVO> conversations = new ArrayList<>();
        for (var entry : groupedByPartner.entrySet()) {
            Long partnerId = entry.getKey();
            List<Message> msgs = entry.getValue();

            var lastMsg = msgs.get(0);
            long unreadCount = msgs.stream()
                    .filter(m -> m.getFromUserId().equals(partnerId) && m.getIsRead() == 0)
                    .count();

            var partner = userMapper.selectById(partnerId);

            conversations.add(ConversationVO.builder()
                    .partnerId(partnerId)
                    .partnerUsername(partner != null ? partner.getUsername() : "未知用户")
                    .partnerAvatar(partner != null ? partner.getAvatar() : null)
                    .lastContent(lastMsg.getContent())
                    .lastTime(lastMsg.getCreateTime())
                    .unreadCount(unreadCount)
                    .build());
        }

        return conversations;
    }

    @Override
    public List<MessageVO> getMessagesWithPartner(Long userId, Long partnerId) {
        var messages = messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .and(w -> w
                                .and(w1 -> w1.eq(Message::getFromUserId, userId).eq(Message::getToUserId, partnerId))
                                .or(w2 -> w2.eq(Message::getFromUserId, partnerId).eq(Message::getToUserId, userId)))
                        .eq(Message::getType, 0)
                        .orderByAsc(Message::getCreateTime));

        return toMessageVOList(messages);
    }

    @Override
    public List<MessageVO> getSystemNotifications(Long userId) {
        var messages = messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getToUserId, userId)
                        .eq(Message::getType, 1)
                        .orderByDesc(Message::getCreateTime));

        return toMessageVOList(messages);
    }

    @Override
    public void markAsRead(Long userId, Long partnerId) {
        var unreadMessages = messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getFromUserId, partnerId)
                        .eq(Message::getToUserId, userId)
                        .eq(Message::getType, 0)
                        .eq(Message::getIsRead, 0));

        for (var msg : unreadMessages) {
            msg.setIsRead(1);
            messageMapper.updateById(msg);
        }
    }

    @Override
    public void markSingleRead(Long userId, Long messageId) {
        var message = messageMapper.selectById(messageId);
        if (message != null && message.getToUserId().equals(userId)) {
            message.setIsRead(1);
            messageMapper.updateById(message);
        }
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return messageMapper.selectCount(
                new LambdaQueryWrapper<Message>()
                        .eq(Message::getToUserId, userId)
                        .eq(Message::getIsRead, 0));
    }

    @Override
    public void sendSystemNotification(Long toUserId, String title, String content, Long relatedId) {
        var message = new Message();
        message.setType(1);
        message.setToUserId(toUserId);
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedId(relatedId);
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    private List<MessageVO> toMessageVOList(List<Message> messages) {
        var userIds = new HashSet<Long>();
        for (var msg : messages) {
            if (msg.getFromUserId() != null) userIds.add(msg.getFromUserId());
            if (msg.getToUserId() != null) userIds.add(msg.getToUserId());
        }

        var userMap = new HashMap<Long, User>();
        for (var uid : userIds) {
            userMap.put(uid, userMapper.selectById(uid));
        }

        return messages.stream().map(msg -> {
            var fromUser = userMap.get(msg.getFromUserId());
            var toUser = userMap.get(msg.getToUserId());
            return MessageVO.builder()
                    .id(msg.getId())
                    .type(msg.getType())
                    .fromUserId(msg.getFromUserId())
                    .fromUsername(fromUser != null ? fromUser.getUsername() : null)
                    .fromAvatar(fromUser != null ? fromUser.getAvatar() : null)
                    .toUserId(msg.getToUserId())
                    .toUsername(toUser != null ? toUser.getUsername() : null)
                    .title(msg.getTitle())
                    .content(msg.getContent())
                    .relatedId(msg.getRelatedId())
                    .isRead(msg.getIsRead())
                    .createTime(msg.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
    }
}
