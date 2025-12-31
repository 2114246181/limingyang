package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.Order;
import com.parking.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public Result<Order> create(@RequestAttribute Long userId, @RequestBody Map<String, Object> params) {
        Long spaceId = Long.valueOf(params.get("spaceId").toString());
        LocalDateTime startTime = LocalDateTime.parse(params.get("startTime").toString());
        LocalDateTime endTime = LocalDateTime.parse(params.get("endTime").toString());
        return Result.success(orderService.create(userId, spaceId, startTime, endTime));
    }

    @GetMapping("/my")
    public Result<PageResult<Order>> myOrders(@RequestAttribute Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.pageByUser(userId, pageNum, pageSize, status));
    }

    @GetMapping("/owner")
    public Result<PageResult<Order>> ownerOrders(@RequestAttribute Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.pageByOwner(userId, pageNum, pageSize, status));
    }

    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    @PostMapping("/pay/{id}")
    public Result<Void> pay(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer payType = Integer.valueOf(params.get("payType").toString());
        String payNo = "PAY" + System.currentTimeMillis();
        orderService.pay(id, payType, payNo);
        return Result.success();
    }

    @PostMapping("/complete/{id}")
    public Result<Void> complete(@PathVariable Long id) {
        orderService.complete(id);
        return Result.success();
    }

    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return Result.success();
    }
}
