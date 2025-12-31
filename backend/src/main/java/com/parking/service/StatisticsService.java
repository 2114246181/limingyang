package com.parking.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.entity.Order;
import com.parking.entity.ParkingSpace;
import com.parking.entity.User;
import com.parking.mapper.OrderMapper;
import com.parking.mapper.ParkingSpaceMapper;
import com.parking.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final UserMapper userMapper;
    private final ParkingSpaceMapper parkingSpaceMapper;
    private final OrderMapper orderMapper;

    public Map<String, Object> getDashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("userCount", userMapper.selectCount(null));
        result.put("ownerCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 1)));
        result.put("spaceCount", parkingSpaceMapper.selectCount(null));
        result.put("activeSpaceCount", parkingSpaceMapper.selectCount(new LambdaQueryWrapper<ParkingSpace>().eq(ParkingSpace::getStatus, 1)));
        result.put("orderCount", orderMapper.selectCount(null));
        result.put("completedOrderCount", orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3)));
        
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (Order order : orderMapper.selectList(new LambdaQueryWrapper<Order>().eq(Order::getStatus, 3))) {
            totalRevenue = totalRevenue.add(order.getTotalPrice());
        }
        result.put("totalRevenue", totalRevenue);
        return result;
    }
}
