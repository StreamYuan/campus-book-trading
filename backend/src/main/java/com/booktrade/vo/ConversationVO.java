package com.booktrade.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ConversationVO {
    private Long partnerId;
    private String partnerUsername;
    private String partnerAvatar;
    private String lastContent;
    private LocalDateTime lastTime;
    private Long unreadCount;
}
