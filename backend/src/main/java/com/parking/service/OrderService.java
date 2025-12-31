package com.parking.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.parking.common.PageResult;
import com.parking.entity.Income;
import com.parking.entity.Order;
import com.parking.entity.ParkingSpace;
import com.parking.mapper.IncomeMapper;
import com.parking.mapper.OrderMapper;
import com.parking.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderMapper orderMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final IncomeMapper incomeMapper;
    private final MessageService messageService;

    @Transactional
    public Order create(Long userId, Long spaceId, LocalDateTime startTime, LocalDateTime endTime) {
        ParkingSpace space = parkingSpaceMapper.selectById(spaceId);
        if (space == null || space.getStatus() != 1 || space.getAvailable() != 1) {
            throw new RuntimeException("车位不可用");
        }
        long hours = Duration.between(startTime, endTime).toHours();
        if (hours <= 0) hours = 1;
        BigDecimal totalPrice = space.getPricePerHour().multiply(BigDecimal.valueOf(hours));
        
        Order order = new Order();
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        order.setUserId(userId);
        order.setOwnerId(space.getOwnerId());
        order.setSpaceId(spaceId);
        order.setStartTime(startTime);
        order.setEndTime(endTime);
        order.setTotalPrice(totalPrice);
        order.setStatus(0);
        orderMapper.insert(order);
        
        space.setAvailable(0);
        parkingSpaceMapper.updateById(space);
        
        messageService.sendOrderNotice(space.getOwnerId(), "新订单通知", "您有新的车位预约订单，订单号：" + order.getOrderNo());
        return order;
    }

    public PageResult<Order> pageByUser(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public PageResult<Order> pageByOwner(Long ownerId, Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOwnerId, ownerId);
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public PageResult<Order> pageForAdmin(Integer pageNum, Integer pageSize, Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    @Transactional
    public void pay(Long orderId, Integer payType, String payNo) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常");
        }
        order.setStatus(1);
        order.setPayType(payType);
        order.setPayNo(payNo);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
        messageService.sendPayNotice(order.getUserId(), "支付成功", "订单" + order.getOrderNo() + "支付成功");
    }

    @Transactional
    public void complete(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) return;
        order.setStatus(3);
        orderMapper.updateById(order);
        
        ParkingSpace space = parkingSpaceMapper.selectById(order.getSpaceId());
        if (space != null) {
            space.setAvailable(1);
            parkingSpaceMapper.updateById(space);
        }
        
        Income income = new Income();
        income.setOwnerId(order.getOwnerId());
        income.setOrderId(orderId);
        income.setSpaceId(order.getSpaceId());
        income.setAmount(order.getTotalPrice());
        income.setPlatformFee(order.getTotalPrice().multiply(new BigDecimal("0.1")));
        income.setActualAmount(order.getTotalPrice().multiply(new BigDecimal("0.9")));
        income.setStatus(0);
        incomeMapper.insert(income);
    }

    @Transactional
    public void cancel(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) return;
        order.setStatus(4);
        orderMapper.updateById(order);
        
        ParkingSpace space = parkingSpaceMapper.selectById(order.getSpaceId());
        if (space != null) {
            space.setAvailable(1);
            parkingSpaceMapper.updateById(space);
        }
    }

    public Order getById(Long id) {
        return orderMapper.selectById(id);
    }
}
