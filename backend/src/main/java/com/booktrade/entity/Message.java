package com.booktrade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("tb_message")
public class Message {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 类型：0-私信，1-系统通知 */
    private Integer type;

    /** 发送者ID（系统通知时为NULL） */
    private Long fromUserId;

    /** 接收者ID */
    private Long toUserId;

    /** 标题（系统通知使用） */
    private String title;

    /** 消息内容 */
    private String content;

    /** 关联ID（订单ID等） */
    private Long relatedId;

    /** 是否已读：0-未读，1-已读 */
    private Integer isRead;

    /** 创建时间 */
    private LocalDateTime createTime;
}
