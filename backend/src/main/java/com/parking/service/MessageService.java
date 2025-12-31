package com.parking.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.parking.common.PageResult;
import com.parking.entity.Message;
import com.parking.mapper.MessageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageMapper messageMapper;

    public void send(Long userId, String title, String content, Integer type) {
        Message message = new Message();
        message.setUserId(userId);
        message.setTitle(title);
        message.setContent(content);
        message.setType(type);
        message.setIsRead(0);
        messageMapper.insert(message);
    }

    public void sendSystemNotice(Long userId, String title, String content) {
        send(userId, title, content, 1);
    }

    public void sendOrderNotice(Long userId, String title, String content) {
        send(userId, title, content, 2);
    }

    public void sendPayNotice(Long userId, String title, String content) {
        send(userId, title, content, 3);
    }

    public PageResult<Message> pageByUser(Long userId, Integer pageNum, Integer pageSize) {
        Page<Message> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserId, userId).orderByDesc(Message::getCreateTime);
        Page<Message> result = messageMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public void markRead(Long id) {
        Message message = new Message();
        message.setId(id);
        message.setIsRead(1);
        messageMapper.updateById(message);
    }

    public Long countUnread(Long userId) {
        return messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId).eq(Message::getIsRead, 0));
    }
}
