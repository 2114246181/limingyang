package com.parking.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_feedback")
public class Feedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long orderId;
    private Long spaceId;
    private Integer rating; // 1-5星
    private String type; // suggestion, bug, complaint, other
    private String content;
    private String images;
    private String contact; // 联系方式
    private Integer status; // 0-待处理 1-处理中 2-已处理
    private String reply; // 管理员回复
    private LocalDateTime replyTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
