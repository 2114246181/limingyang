package com.parking.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_income")
public class Income {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long ownerId;
    private Long orderId;
    private Long spaceId;
    private BigDecimal amount;
    private BigDecimal platformFee;
    private BigDecimal actualAmount;
    private Integer status; // 0-待结算 1-已结算
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime settleTime;
}
