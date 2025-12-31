package com.parking.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer type; // 1-系统通知 2-订单通知 3-支付通知
    private Integer isRead; // 0-未读 1-已读
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
