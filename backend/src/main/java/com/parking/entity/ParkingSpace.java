package com.parking.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_parking_space")
public class ParkingSpace {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long ownerId;
    private String spaceName;
    private String address;
    private String location; // 经纬度
    private String description;
    private String images;
    private BigDecimal pricePerHour;
    private Integer status; // 0-待审核 1-已上架 2-已下架 3-审核拒绝
    private Integer available; // 0-已占用 1-空闲
    private String availableTime; // 可用时间段JSON
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
