package com.booktrade.vo;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class MessageVO {
    private Long id;
    private Integer type;
    private Long fromUserId;
    private String fromUsername;
    private String fromAvatar;
    private Long toUserId;
    private String toUsername;
    private String title;
    private String content;
    private Long relatedId;
    private Integer isRead;
    private LocalDateTime createTime;
}
