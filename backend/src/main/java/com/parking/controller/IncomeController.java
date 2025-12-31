package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.Income;
import com.parking.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/income")
@RequiredArgsConstructor
public class IncomeController {
    private final IncomeService incomeService;

    @GetMapping
    public Result<PageResult<Income>> list(@RequestAttribute Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(incomeService.pageByOwner(userId, pageNum, pageSize));
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(@RequestAttribute Long userId) {
        return Result.success(incomeService.statistics(userId));
    }
}
