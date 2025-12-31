package com.parking.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.parking.common.PageResult;
import com.parking.entity.Feedback;
import com.parking.mapper.FeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private final FeedbackMapper feedbackMapper;

    public void create(Feedback feedback) {
        feedbackMapper.insert(feedback);
    }

    public PageResult<Feedback> pageBySpace(Long spaceId, Integer pageNum, Integer pageSize) {
        Page<Feedback> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getSpaceId, spaceId).orderByDesc(Feedback::getCreateTime);
        Page<Feedback> result = feedbackMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public PageResult<Feedback> pageAll(Integer pageNum, Integer pageSize) {
        Page<Feedback> page = new Page<>(pageNum, pageSize);
        Page<Feedback> result = feedbackMapper.selectPage(page, null);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public PageResult<Feedback> pageForAdmin(Integer pageNum, Integer pageSize, String type, Integer status, String keyword) {
        Page<Feedback> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(type)) {
            wrapper.eq(Feedback::getType, type);
        }
        if (status != null) {
            wrapper.eq(Feedback::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Feedback::getContent, keyword);
        }
        wrapper.orderByDesc(Feedback::getCreateTime);
        Page<Feedback> result = feedbackMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        LambdaQueryWrapper<Feedback> totalWrapper = new LambdaQueryWrapper<>();
        stats.put("total", feedbackMapper.selectCount(totalWrapper));
        
        LambdaQueryWrapper<Feedback> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Feedback::getStatus, 0);
        stats.put("pending", feedbackMapper.selectCount(pendingWrapper));
        
        LambdaQueryWrapper<Feedback> processedWrapper = new LambdaQueryWrapper<>();
        processedWrapper.eq(Feedback::getStatus, 2);
        stats.put("processed", feedbackMapper.selectCount(processedWrapper));
        
        LambdaQueryWrapper<Feedback> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(Feedback::getCreateTime, LocalDate.now().atStartOfDay());
        stats.put("today", feedbackMapper.selectCount(todayWrapper));
        
        return stats;
    }

    public void reply(Long id, Integer status, String reply) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            feedback.setStatus(status);
            feedback.setReply(reply);
            feedback.setReplyTime(LocalDateTime.now());
            feedbackMapper.updateById(feedback);
        }
    }

    public void delete(Long id) {
        feedbackMapper.deleteById(id);
    }
}
