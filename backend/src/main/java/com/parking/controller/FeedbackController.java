package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.Feedback;
import com.parking.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {
    private final FeedbackService feedbackService;

    @PostMapping
    public Result<Void> create(@RequestAttribute Long userId, @RequestBody Feedback feedback) {
        feedback.setUserId(userId);
        feedbackService.create(feedback);
        return Result.success();
    }

    @PostMapping("/submit")
    public Result<Void> submit(@RequestAttribute Long userId, @RequestBody Map<String, String> params) {
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setType(params.get("type"));
        feedback.setContent(params.get("content"));
        feedback.setContact(params.get("contact"));
        feedback.setStatus(0);
        feedbackService.create(feedback);
        return Result.success();
    }

    @GetMapping("/space/{spaceId}")
    public Result<PageResult<Feedback>> listBySpace(@PathVariable Long spaceId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(feedbackService.pageBySpace(spaceId, pageNum, pageSize));
    }
}
