package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.Feedback;
import com.parking.entity.Order;
import com.parking.entity.ParkingSpace;
import com.parking.entity.User;
import com.parking.service.FeedbackService;
import com.parking.service.OrderService;
import com.parking.service.ParkingSpaceService;
import com.parking.service.StatisticsService;
import com.parking.service.UserService;
import com.parking.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final ParkingSpaceService parkingSpaceService;
    private final OrderService orderService;
    private final StatisticsService statisticsService;
    private final SystemConfigService systemConfigService;
    private final FeedbackService feedbackService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(statisticsService.getDashboard());
    }

    @GetMapping("/user")
    public Result<PageResult<User>> userList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role) {
        return Result.success(userService.page(pageNum, pageSize, keyword, role));
    }

    @PutMapping("/user/status/{id}")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }

    @GetMapping("/space")
    public Result<PageResult<ParkingSpace>> spaceList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(parkingSpaceService.pageForAdmin(pageNum, pageSize, status));
    }

    @PutMapping("/space/audit/{id}")
    public Result<Void> auditSpace(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer status = Integer.valueOf(params.get("status").toString());
        String reason = params.get("reason") != null ? params.get("reason").toString() : null;
        parkingSpaceService.audit(id, status, reason);
        return Result.success();
    }

    @GetMapping("/order")
    public Result<PageResult<Order>> orderList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.pageForAdmin(pageNum, pageSize, status));
    }

    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        return Result.success(systemConfigService.getAll());
    }

    @PostMapping("/config")
    public Result<Void> saveConfig(@RequestBody Map<String, Object> config) {
        systemConfigService.saveAll(config);
        return Result.success();
    }

    // 反馈管理
    @GetMapping("/feedback/list")
    public Result<PageResult<Feedback>> feedbackList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(feedbackService.pageForAdmin(pageNum, pageSize, type, status, keyword));
    }

    @GetMapping("/feedback/stats")
    public Result<Map<String, Object>> feedbackStats() {
        return Result.success(feedbackService.getStats());
    }

    @PostMapping("/feedback/reply")
    public Result<Void> replyFeedback(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        String reply = params.get("reply").toString();
        feedbackService.reply(id, status, reply);
        return Result.success();
    }

    @DeleteMapping("/feedback/{id}")
    public Result<Void> deleteFeedback(@PathVariable Long id) {
        feedbackService.delete(id);
        return Result.success();
    }
}
