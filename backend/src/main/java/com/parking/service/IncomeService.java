package com.parking.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.parking.common.PageResult;
import com.parking.entity.Income;
import com.parking.mapper.IncomeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class IncomeService {
    private final IncomeMapper incomeMapper;

    public PageResult<Income> pageByOwner(Long ownerId, Integer pageNum, Integer pageSize) {
        Page<Income> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Income> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Income::getOwnerId, ownerId).orderByDesc(Income::getCreateTime);
        Page<Income> result = incomeMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public Map<String, Object> statistics(Long ownerId) {
        LambdaQueryWrapper<Income> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Income::getOwnerId, ownerId);
        
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal settledIncome = BigDecimal.ZERO;
        BigDecimal pendingIncome = BigDecimal.ZERO;
        
        for (Income income : incomeMapper.selectList(wrapper)) {
            totalIncome = totalIncome.add(income.getActualAmount());
            if (income.getStatus() == 1) {
                settledIncome = settledIncome.add(income.getActualAmount());
            } else {
                pendingIncome = pendingIncome.add(income.getActualAmount());
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalIncome", totalIncome);
        result.put("settledIncome", settledIncome);
        result.put("pendingIncome", pendingIncome);
        return result;
    }
}
