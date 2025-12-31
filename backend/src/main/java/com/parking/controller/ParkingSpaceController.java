package com.parking.controller;

import com.parking.common.PageResult;
import com.parking.common.Result;
import com.parking.entity.ParkingSpace;
import com.parking.service.ParkingSpaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/space")
@RequiredArgsConstructor
public class ParkingSpaceController {
    private final ParkingSpaceService parkingSpaceService;

    @PostMapping
    public Result<Void> create(@RequestAttribute Long userId, @RequestBody ParkingSpace space) {
        space.setOwnerId(userId);
        parkingSpaceService.create(space);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody ParkingSpace space) {
        parkingSpaceService.update(space);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        parkingSpaceService.delete(id);
        return Result.success();
    }

    @GetMapping("/detail/{id}")
    public Result<ParkingSpace> detail(@PathVariable Long id) {
        return Result.success(parkingSpaceService.getById(id));
    }

    @GetMapping("/my")
    public Result<PageResult<ParkingSpace>> mySpaces(@RequestAttribute Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(parkingSpaceService.pageByOwner(userId, pageNum, pageSize));
    }

    @GetMapping("/search")
    public Result<PageResult<ParkingSpace>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(parkingSpaceService.search(keyword, location, pageNum, pageSize));
    }

    @PutMapping("/available/{id}")
    public Result<Void> updateAvailable(@PathVariable Long id, @RequestParam Integer available) {
        parkingSpaceService.updateAvailable(id, available);
        return Result.success();
    }
}
